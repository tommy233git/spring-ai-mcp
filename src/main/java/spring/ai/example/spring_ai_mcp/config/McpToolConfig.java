package spring.ai.example.spring_ai_mcp.config;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import spring.ai.example.spring_ai_mcp.service.WeatherService;

/**
 * MCP工具配置类
 * 提供两个数字相加的工具
 */
@Configuration
public class McpToolConfig {

    /**
     * 两个数字相加的工具Function Bean
     * Spring AI MCP会自动识别并注册此Function为MCP工具
     */
    @Bean
    public ToolCallbackProvider weatherTools(WeatherService weatherService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(weatherService)
                .build();
    }
}
