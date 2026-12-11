package nl.topicus.day4.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

@Logged
@Interceptor
// Step 2: comment out @Priority and rerun -> nothing is logged because the interceptor is not enabled.
// Step 3: restore @Priority and rerun -> the interceptor is enabled and logs around the target call.
@Priority(Interceptor.Priority.APPLICATION)
public class LoggingInterceptor {
    @AroundInvoke
    public Object log(InvocationContext context) throws Exception {
        System.out.println("Interceptor before " + context.getMethod().getName());
        // Step 4: remove context.proceed() (and return null) to show that neither the next
        // interceptor nor the target method runs, and the caller receives null.
        Object result = context.proceed();
        System.out.println("Interceptor after " + context.getMethod().getName());
        return result;
    }
}
