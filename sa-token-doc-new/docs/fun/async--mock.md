---
title: "Sa-Token 异步 & Mock 上下文"
keywords: "Sa-Token,sa-token,satoken,Sa-Token文档,异步 & Mock 上下文,附录"
description: "Sa-Token 异步与 Mock 上下文：new Thread、线程池、@Async、@Scheduled、MQ 等非 Web 线程调 StpUtil 会抛上下文未初始化。需 setMockContext 并写入 token；WebFlux 用 SaReactorSyncHolder.setContext。"
---

# 异步 & Mock 上下文

### 异步上下文

有一些方法（例如`StpUtil.isLogin()`）只可以在同步的 Web 上下文中才可以调用，如果在异步上下文中调用则会抛出异常：

``` text
cn.dev33.satoken.exception.SaTokenContextException: SaTokenContext 上下文尚未初始化
```

这是因为这些方法需要从前端的 `HttpServletRequest` 中读取 Token 参数，而异步上下文通常不是一次“请求”，不具有 `HttpServletRequest` 的概念，所以无法成功调用。

一般哪些场景属于异步上下文？
- 通过 `new Thread(() -> { ... }).start()` 启动子线程。
- 通过 `taskExecutor.execute(() -> { ... })` 线程池启动异步任务。
- 通过 `@Async` 注解标注的方法。
- 通过 `@Scheduled(cron = "")` 启动的定时任务。
- 消息队列中消费消息的函数。
- ...

凡是不通过 web 请求调用触发的线程，在 Sa-Token 中均属于异步上下文，也可以称作 “非 Web 上下文”。

此时调用 `StpUtil.isLogin()`、`StpUtil.getLoginId()` 等需要 Web 上下文的 API，就会抛出上述异常。

如果你需要在 非 Web 上下文 中调用上述 API，则需要手动 mock 一个上下文，才可以调用成功：

例如：
``` java
// 【异步】new Thread  
@RequestMapping("isLogin2")
public SaResult isLogin2() {
	System.out.println("是否登录：" + StpUtil.isLogin());
	String tokenValue = StpUtil.getTokenValue();
	new Thread(() -> {
		SaTokenContextMockUtil.setMockContext(()->{
			StpUtil.setTokenValueToStorage(tokenValue);
			System.out.println("是否登录：" + StpUtil.isLogin());
		});
	}).start();
	return SaResult.data(StpUtil.getTokenValue());
}
```

参考上述方法，你需要先调用 `SaTokenContextMockUtil.setMockContext(() -> { ... })` Mock 出一个 Web 上下文填充到上下文管理器中，
然后在 Mock 上下文范围内调用 `StpUtil.setTokenValueToStorage(tokenValue)` 指定当前上下文的 token 值，其效果等同于在 web 上下文中前端提交了此 token 值。

更多使用姿势请参考仓库示例：[Async-TestController.java](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-async/src/main/java/com/pj/test/TestController.java)


### JDK 25 结构化并发中的上下文

如果由应用自己管理上下文的生命周期，可以实现 `SaTokenContextForReadOnly`，用 [ScopedValue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ScopedValue.html) 绑定一次调用的上下文。在绑定范围内打开 [StructuredTaskScope](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/StructuredTaskScope.html)，通过 `fork` 创建的子任务就能用 `SaHolder` 读取它。退出绑定范围时，即使抛出异常，也会自动恢复外层绑定。

下面是一个独立 Java 程序，使用 `sa-token-core` 的 Mock 对象演示只读访问。JDK 25 中 `ScopedValue` 已正式发布，`StructuredTaskScope` 仍是预览 API。将代码保存为 `ScopedContextDemo.java`，在 JDK 25 下用 `java --enable-preview --source 25 -cp sa-token-core-1.46.0.jar ScopedContextDemo.java` 运行，输出为 `request-1`。

```java
import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.SaTokenContextForReadOnly;
import cn.dev33.satoken.context.mock.SaRequestForMock;
import cn.dev33.satoken.context.mock.SaResponseForMock;
import cn.dev33.satoken.context.mock.SaStorageForMock;
import cn.dev33.satoken.context.model.SaTokenContextModelBox;
import cn.dev33.satoken.exception.SaTokenContextException;
import java.util.concurrent.StructuredTaskScope;

public class ScopedContextDemo implements SaTokenContextForReadOnly {
    private static final ScopedValue<SaTokenContextModelBox> CONTEXT = ScopedValue.newInstance();

    @Override
    public boolean isValid() {
        return CONTEXT.isBound();
    }

    @Override
    public SaTokenContextModelBox getModelBox() {
        if (!isValid()) {
            throw new SaTokenContextException("SaTokenContext 上下文尚未初始化");
        }
        return CONTEXT.get();
    }

    public static void main(String[] args) throws InterruptedException {
        // 独立应用启动时注册一次
        SaManager.setSaTokenContext(new ScopedContextDemo());

        // 每次调用单独创建并绑定上下文
        var storage = new SaStorageForMock().set("traceId", "request-1");
        var box = new SaTokenContextModelBox(new SaRequestForMock(), new SaResponseForMock(), storage);
        Object traceId = ScopedValue.where(CONTEXT, box).call(() -> {
            try (var scope = StructuredTaskScope.open()) {
                var task = scope.fork(() -> SaHolder.getStorage().get("traceId"));
                scope.join();
                return task.get();
            }
        });
        System.out.println(traceId);
    }
}
```

- `SaManager.setSaTokenContext` 会替换全局实现。请勿在每个请求中切换，也不要直接覆盖 Web 框架已注册的上下文。此只读实现不通过 `setContext` 和 `clearContext` 管理绑定。
- 子任务共享同一个对象。绑定不会让请求、响应或存储对象变得线程安全。不要在多个子任务中并发修改它们，也不要让它们超出请求的生命周期。
- 普通线程池、`@Async` 和 `CompletableFuture.supplyAsync` 不会自动继承此绑定。使用虚拟线程本身也不保证继承。

### 响应式上下文

在 WebFlux / Spring Cloud 等响应式环境下调用 Sa-Token 的同步 API 也有可能发生上下文异常：

```
cn.dev33.satoken.exception.SaTokenContextException: SaTokenContext 上下文尚未初始化
	at cn.dev33.satoken.context.SaTokenContextForThreadLocalStaff.getModelBox(SaTokenContextForThreadLocalStaff.java:73) ~[classes/:na]
	Suppressed: reactor.core.publisher.FluxOnAssembly$OnAssemblyException: 
Error has been observed at the following site(s):
	*__checkpoint ⇢ cn.dev33.satoken.reactor.filter.SaReactorFilter [DefaultWebFilterChain]
	*__checkpoint ⇢ cn.dev33.satoken.reactor.filter.SaFirewallCheckFilterForReactor [DefaultWebFilterChain]
	*__checkpoint ⇢ cn.dev33.satoken.reactor.filter.SaTokenCorsFilterForReactor [DefaultWebFilterChain]
	*__checkpoint ⇢ cn.dev33.satoken.reactor.filter.SaTokenContextFilterForReactor [DefaultWebFilterChain]
	*__checkpoint ⇢ HTTP GET "/test/isLogin" [ExceptionHandlingWebHandler]
```

如果是在自定义 Filter 中报的这个错，需要你在调用 Sa-Token 的同步 API 之前手动 set 一下上下文：
``` java
// 自定义过滤器
@Component
public class MyFilter implements WebFilter {
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		try {
			// 先 set 上下文，再调用 Sa-Token 同步 API，并在 finally 里清除上下文
			SaReactorSyncHolder.setContext(exchange);
			System.out.println(StpUtil.isLogin());
		}
		finally {
			SaReactorSyncHolder.clearContext();
		}
		return chain.filter(exchange);
	}
}
```

参考：[MyFilter.java](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-webflux-springboot3/src/main/java/com/pj/satoken/MyFilter.java)

在 Controller 里同理：

``` java
@RequestMapping("isLogin2")
public SaResult isLogin2(ServerWebExchange exchange) {
	SaResult res = SaReactorSyncHolder.setContext(exchange, ()->{
		System.out.println("是否登录：" + StpUtil.isLogin());
		return SaResult.data(StpUtil.getTokenInfo());
	});
	return SaResult.data(res);
}
```

更多示例请参考：
[TestController.java](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-webflux-springboot3/src/main/java/com/pj/test/TestController.java)