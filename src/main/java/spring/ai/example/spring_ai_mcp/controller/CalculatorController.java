//package spring.ai.example.spring_ai_mcp.controller;
//
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Flux;
//import spring.ai.example.spring_ai_mcp.config.McpToolConfig.AddRequest;
//
//import java.time.Duration;
//
///**
// * 计算器REST API控制器
// * 提供普通和流式的加法接口用于测试
// */
//@RestController
//@RequestMapping("/api/calculator")
//public class CalculatorController {
//
//    /**
//     * 普通加法接口（GET方式）
//     * GET /api/calculator/add?a=5&b=3
//     * 返回：{"result": 8.0}
//     */
//    @GetMapping("/add")
//    public AddResponse add(@RequestParam double a, @RequestParam double b) {
//        return new AddResponse(a + b);
//    }
//
//    /**
//     * 普通加法接口（POST方式）
//     * POST /api/calculator/add
//     * Body: {"a": 5, "b": 3}
//     * 返回：{"result": 8.0}
//     */
//    @PostMapping("/add")
//    public AddResponse addPost(@RequestBody AddRequest request) {
//        return new AddResponse(request.a() + request.b());
//    }
//
//    /**
//     * 流式加法接口（GET方式，SSE）
//     * GET /api/calculator/add-stream?a=5&b=3
//     * 返回SSE流：
//     *   data: 开始计算 5.0 + 3.0
//     *   data: 计算中...
//     *   data: 结果：8.0
//     */
//    @GetMapping(value = "/add-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public Flux<String> addStream(@RequestParam double a, @RequestParam double b) {
//        return Flux.just(
//            "开始计算 " + a + " + " + b,
//            "计算中...",
//            "结果：" + (a + b)
//        ).delayElements(Duration.ofMillis(500));
//    }
//
//    /**
//     * 流式加法接口（POST方式，SSE）
//     * POST /api/calculator/add-stream
//     * Body: {"a": 5, "b": 3}
//     * 返回SSE流
//     */
//    @PostMapping(value = "/add-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public Flux<String> addStreamPost(@RequestBody AddRequest request) {
//        return Flux.just(
//            "开始计算 " + request.a() + " + " + request.b(),
//            "计算中...",
//            "结果：" + (request.a() + request.b())
//        ).delayElements(Duration.ofMillis(500));
//    }
//
//    /**
//     * 加法响应DTO
//     */
//    public record AddResponse(double result) {}
//}
