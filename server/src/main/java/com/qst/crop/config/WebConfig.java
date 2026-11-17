package com.qst.crop.config;

import com.qst.crop.security.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.File;

/**
 * 跨域、拦截器、静态资源映射
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${app.upload-path}")
    private String uploadPath;

    @Value("${app.upload-url-prefix:/upload}")
    private String uploadUrlPrefix;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        // 只放行登录/注册；/api/auth/me 需要拦截器解析 token，不能整体放行
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/bank/auth/login",
                        "/api/market/**",
                        "/api/public/**",
                        "/api/trace/view/**",
                        "/api/season/calendar",
                        "/api/product/list",
                        "/api/product/detail/**",
                        "/api/season/detail/**",
                        "/api/trace/summary/**",
                        "/api/farmer/home/**",
                        "/api/farmer/rules",
                        "/api/finance/products",
                        "/api/knowledge/questions",
                        "/api/feed/list",
                        "/api/feed/detail/**",
                        "/api/knowledge/list",
                        "/api/knowledge/detail/**"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = uploadPath.endsWith(File.separator) ? uploadPath : uploadPath + File.separator;
        registry.addResourceHandler(uploadUrlPrefix + "/**")
                .addResourceLocations("file:" + path);

        // 前端打包产物放在 classpath:/static 下，单端口访问 http://localhost:9090
        // 找不到的路径统一回落到 index.html，交给前端路由处理（SPA history 模式）
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws java.io.IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (resourcePath.startsWith("api/") || resourcePath.startsWith("upload/")
                                || resourcePath.contains(".")) {
                            return null;
                        }
                        Resource index = new ClassPathResource("static/index.html");
                        return index.exists() ? index : null;
                    }
                });
    }
}
