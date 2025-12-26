package com.childenglish.service;

import com.childenglish.config.ElasticsearchProperties;
import com.childenglish.entity.Message;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentBuilder;
import org.elasticsearch.xcontent.XContentFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class MessageSearchService {

    private static final Logger logger = LoggerFactory.getLogger(MessageSearchService.class);

    @Autowired
    private ObjectProvider<RestHighLevelClient> clientProvider;

    @Autowired
    private ElasticsearchProperties props;

    public void indexMessage(Message message) {
        RestHighLevelClient client = clientProvider.getIfAvailable();
        if (client == null || !props.isEnabled()) {
            return;
        }
        if (message == null || message.getId() == null) {
            return;
        }

        try {
            ensureIndex(client);

            Map<String, Object> doc = new HashMap<>();
            doc.put("messageId", message.getId());
            doc.put("senderId", message.getSenderId());
            doc.put("receiverId", message.getReceiverId());
            doc.put("conversationKey", conversationKey(message.getSenderId(), message.getReceiverId()));
            doc.put("content", message.getContent());
            doc.put("messageType", message.getMessageType());
            doc.put("attachments", message.getAttachments());
            doc.put("readStatus", message.getReadStatus());
            doc.put("createTime", message.getCreateTime() != null ? message.getCreateTime().getTime() : null);

            IndexRequest indexRequest = new IndexRequest(props.getIndex())
                    .id(String.valueOf(message.getId()))
                    .source(doc);

            client.index(indexRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            logger.warn("Index message to ES failed (ignored): messageId={}, error={}",
                    message.getId(), e.getMessage());
        }
    }

    public List<Map<String, Object>> searchConversation(Long currentUserId,
                                                        Long otherUserId,
                                                        String keyword,
                                                        int page,
                                                        int size) {
        RestHighLevelClient client = clientProvider.getIfAvailable();
        if (client == null || !props.isEnabled()) {
            return Collections.emptyList();
        }
        if (currentUserId == null || otherUserId == null) {
            return Collections.emptyList();
        }

        String safeKeyword = keyword != null ? keyword.trim() : "";
        if (safeKeyword.isEmpty()) {
            return Collections.emptyList();
        }

        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int from = (safePage - 1) * safeSize;

        try {
            ensureIndex(client);

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery("conversationKey", conversationKey(currentUserId, otherUserId)))
                    .must(QueryBuilders.matchQuery("content", safeKeyword));

            SearchSourceBuilder source = new SearchSourceBuilder()
                    .query(boolQuery)
                    .from(from)
                    .size(safeSize)
                    .sort("createTime", SortOrder.ASC);

            SearchRequest request = new SearchRequest(props.getIndex()).source(source);
            SearchResponse response = client.search(request, RequestOptions.DEFAULT);

            List<Map<String, Object>> result = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> src = hit.getSourceAsMap();
                Map<String, Object> item = new HashMap<>();

                Object messageId = src.get("messageId");
                item.put("id", messageId);

                item.put("text", src.get("content"));

                Object createTime = src.get("createTime");
                item.put("createTime", createTime);

                Object senderId = src.get("senderId");
                boolean isOwn = senderId != null && String.valueOf(senderId).equals(String.valueOf(currentUserId));
                item.put("isOwn", isOwn);

                item.put("messageType", src.get("messageType"));

                result.add(item);
            }

            return result;
        } catch (Exception e) {
            logger.warn("Search conversation in ES failed (ignored): currentUserId={}, otherUserId={}, error={}",
                    currentUserId, otherUserId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private String conversationKey(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) {
            return "";
        }
        long a = Math.min(userId1, userId2);
        long b = Math.max(userId1, userId2);
        return a + "_" + b;
    }

    private void ensureIndex(RestHighLevelClient client) throws IOException {
        if (client == null) {
            return;
        }

        GetIndexRequest getIndexRequest = new GetIndexRequest(props.getIndex());
        boolean exists = client.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
        if (exists) {
            return;
        }

        CreateIndexRequest createIndexRequest = new CreateIndexRequest(props.getIndex());
        createIndexRequest.settings(
                org.elasticsearch.common.settings.Settings.builder()
                        .put("index.number_of_shards", 1)
                        .put("index.number_of_replicas", 0)
        );

        XContentBuilder mapping = XContentFactory.jsonBuilder();
        mapping.startObject();
        {
            mapping.startObject("properties");
            {
                mapping.startObject("messageId").field("type", "long").endObject();
                mapping.startObject("senderId").field("type", "long").endObject();
                mapping.startObject("receiverId").field("type", "long").endObject();
                mapping.startObject("conversationKey").field("type", "keyword").endObject();
                mapping.startObject("content").field("type", "text").field("analyzer", "standard").endObject();
                mapping.startObject("messageType").field("type", "keyword").endObject();
                mapping.startObject("attachments").field("type", "text").field("index", false).endObject();
                mapping.startObject("readStatus").field("type", "integer").endObject();
                mapping.startObject("createTime").field("type", "date").field("format", "epoch_millis").endObject();
            }
            mapping.endObject();
        }
        mapping.endObject();

        createIndexRequest.mapping(mapping);

        CreateIndexResponse response = client.indices().create(createIndexRequest, RequestOptions.DEFAULT);
        if (!response.isAcknowledged()) {
            throw new IOException("Create ES index not acknowledged: " + props.getIndex());
        }
    }
}
