package com.childenglish.service;

import com.childenglish.entity.CarouselSlide;
import com.childenglish.mapper.CarouselSlideMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarouselService {

    @Autowired
    private CarouselSlideMapper carouselSlideMapper;

    /**
     * 获取所有启用的轮播图
     */
    public List<CarouselSlide> getEnabledSlides() {
        return carouselSlideMapper.findAllEnabled();
    }

    /**
     * 获取所有轮播图（包括禁用的）
     */
    public List<CarouselSlide> getAllSlides() {
        return carouselSlideMapper.findAll();
    }

    /**
     * 根据ID获取轮播图
     */
    public CarouselSlide getSlideById(Long id) {
        return carouselSlideMapper.findById(id);
    }

    /**
     * 添加轮播图
     */
    public CarouselSlide addSlide(CarouselSlide slide) {
        if (slide.getDisplayOrder() == null) {
            slide.setDisplayOrder(0);
        }
        if (slide.getStatus() == null) {
            slide.setStatus(1);
        }
        carouselSlideMapper.insert(slide);
        return slide;
    }

    /**
     * 更新轮播图
     */
    public CarouselSlide updateSlide(CarouselSlide slide) {
        carouselSlideMapper.update(slide);
        return carouselSlideMapper.findById(slide.getId());
    }

    /**
     * 删除轮播图
     */
    public boolean deleteSlide(Long id) {
        return carouselSlideMapper.deleteById(id) > 0;
    }

    /**
     * 更新轮播图状态
     */
    public boolean updateSlideStatus(Long id, Integer status) {
        return carouselSlideMapper.updateStatus(id, status) > 0;
    }
}

