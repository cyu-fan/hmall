package com.hmall.common.config;

import com.hmall.common.utils.UserContext;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.core.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aopalliance.intercept.MethodInterceptor;
/**
 * RabbitMQ 通用配置类
 * 实现自动处理 userId 在消息头的传递与解析
 */
@Configuration
@ConditionalOnClass(RabbitTemplate.class)
public class MqConfig {
    private static final Logger log = LoggerFactory.getLogger(MqConfig.class);

    /**
     * 配置消息转换器
     * 使用 Jackson 实现 JSON 格式的序列化与反序列化
     */
    @Bean
    public MessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // 自动创建消息ID，用于消息去重和追踪
        converter.setCreateMessageIds(true);
        return converter;
    }

    /**
     * 配置 RabbitTemplate
     * 增强消息发送逻辑，自动添加用户上下文信息到消息头
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);

        // 消息发送前处理器：自动添加 userId 到消息头
        rabbitTemplate.setBeforePublishPostProcessors(message -> {
            Long userId = UserContext.getUser();
            if (userId != null) {
                message.getMessageProperties().setHeader("user-id", userId);
                log.info("消息头已添加 userId: {}", userId);
            }
            return message;
        });

        return rabbitTemplate;
    }

    /**
     * 用户上下文拦截器
     * 消费消息时自动从消息头解析 userId 并设置到上下文
     */
    @Bean
    public MethodInterceptor userContextInterceptor() {
        return invocation -> {
            Object[] args = invocation.getArguments();
            Long userId = null; // 先初始化 userId

            if (args.length > 0) {
                for (Object arg : args) {
                    if (arg instanceof Message) {
                        Message message = (Message) arg;
                        userId = (Long) message.getMessageProperties().getHeader("user-id"); // 改为 user-id
                        if (userId != null) {
                            UserContext.setUser(userId);
                            log.info("从消息头解析到 userId: {}", userId);
                        } else {
                            log.warn("消息头中未获取到 user-id，UserContext 未设置");
                        }
                        break;
                    }
                }
            }

            try {
                return invocation.proceed();
            } finally {
                UserContext.removeUser();
                log.info("用户上下文已清除");
            }
        };
    }

    /**
     * 配置消息监听容器工厂
     * 整合消息转换器和用户上下文拦截器
     */
    @Bean
    public RabbitListenerContainerFactory<?> rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            MethodInterceptor userContextInterceptor) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        // 添加拦截器，实现消费时自动设置用户上下文
        factory.setAdviceChain(userContextInterceptor);

        return factory;
    }
}