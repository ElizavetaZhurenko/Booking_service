package byElizavetaZhurenko.booking_service.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.IOException;
import java.time.Duration;

@Slf4j
public class RateLimitFilter implements Filter {

    private final RedisTemplate<String, String> redisTemplate;
    private final int MAX_REQUESTS = 5;
    private final Duration WINDOW = Duration.ofMinutes(1);

    public RateLimitFilter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String clientIp = req.getRemoteAddr();
        String redisKey = "rate-limit:" + clientIp;

        Long current = redisTemplate.opsForValue().increment(redisKey);
        if (current == 1) {
            redisTemplate.expire(redisKey, WINDOW);
        }

        if (current != null && current > MAX_REQUESTS) {
            log.warn("IP {} превысил лимит запросов", clientIp);
            res.setStatus(429);
            res.getWriter().write("Too many requests. Please try again later.");
            return;
        }

        chain.doFilter(request, response);
    }
}
