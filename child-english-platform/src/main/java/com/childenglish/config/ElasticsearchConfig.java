package com.childenglish.config;

import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.message.BasicHeader;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableConfigurationProperties(ElasticsearchProperties.class)
public class ElasticsearchConfig {

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(value = "app.elasticsearch.enabled", havingValue = "true")
    public RestHighLevelClient restHighLevelClient(ElasticsearchProperties props) {
        HttpHost[] hosts = parseHosts(props.getHosts());

        RestClientBuilder builder = RestClient.builder(hosts);

        if (props.getUsername() != null && !props.getUsername().trim().isEmpty()) {
            final BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(props.getUsername(), props.getPassword()));

            builder.setHttpClientConfigCallback(httpClientBuilder ->
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider));

            List<Header> defaultHeaders = new ArrayList<>();
            defaultHeaders.add(new BasicHeader("X-Elastic-Product", "Elasticsearch"));
            builder.setDefaultHeaders(defaultHeaders.toArray(new Header[0]));
        }

        return new RestHighLevelClient(builder);
    }

    private HttpHost[] parseHosts(String hostsValue) {
        if (hostsValue == null || hostsValue.trim().isEmpty()) {
            return new HttpHost[]{HttpHost.create("http://localhost:9200")};
        }

        String[] parts = hostsValue.split(",");
        List<HttpHost> hosts = new ArrayList<>();
        for (String part : parts) {
            String h = part.trim();
            if (!h.isEmpty()) {
                hosts.add(HttpHost.create(h));
            }
        }
        if (hosts.isEmpty()) {
            hosts.add(HttpHost.create("http://localhost:9200"));
        }
        return hosts.toArray(new HttpHost[0]);
    }
}
