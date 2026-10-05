//package com.servicehub.common.config;
//
//
//import com.fasterxml.jackson.databind.DeserializationFeature;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.SerializationFeature;
//import com.fasterxml.jackson.databind.json.JsonMapper;
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import org.springframework.boot.autoconfigure.AutoConfiguration;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Primary;
//
//@AutoConfiguration
//@ConditionalOnClass(name = "com.fasterxml.jackson.databind.ObjectMapper")
//public class JacksonConfig {
//    @Bean
//    @Primary
//    @ConditionalOnMissingBean(ObjectMapper.class)
//    public ObjectMapper objectMapper() {
//        ObjectMapper mapper = new ObjectMapper();
//        mapper.registerModule(new JavaTimeModule());
//        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//        return mapper;
//    }
//
//    @Bean
//    @ConditionalOnMissingBean(name = "errorResponseObjectMapper")
//    public ObjectMapper errorResponseObjectMapper() {
//        return JsonMapper.builder()
//                .findAndAddModules()   // picks up JavaTimeModule and any others on the classpath
//                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
//                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
//                .build();
//    }
//
//}