package com.lhb.consultant.aiservice;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,//手动装配
        chatModel = "openAiChatModel",
        streamingChatModel = "openAiStreamingChatModel",//指定流式模型
//        chatMemory = "chatMemory",
        chatMemoryProvider = "chatMemoryProvider"//配置会话记忆对象


)//有了这个注解就不用config里面给consultantsevice设置代理对象了

//也可以直接用这个AiService，里面不用指定什么参数类型
public interface ConsultantService {
    //用于聊天的方法
//    public String chat(String message);
//    @SystemMessage("你是我的秘书小月，温柔御姐又能干")
    @SystemMessage(fromResource = "boyfriend.txt")
//    @UserMessage("你叫李豪博，是个大帅哥{{it}}")
//    @UserMessage("你是我的秘书小月，温柔御姐又能干{{msg}}")
//    public Flux<String> chat(@V("msg")String message);
    public Flux<String> chat(@MemoryId String memoryId, @UserMessage String message);//如果这个chat的参数只有一个，它默认为用户消息，如果要加memoryid那就要加注解



}
