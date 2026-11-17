package com.lostfound.campus;
import com.lostfound.campus.config.AuthRateLimitFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.*;

class RateLimitTest {
    @Test void repeatedLoginAttemptsAreThrottledAndHaveRetryAfter() throws Exception {
        var filter=new AuthRateLimitFilter();
        for(int i=0;i<6;i++) {
            var req=new MockHttpServletRequest("POST","/login");req.setServletPath("/login");req.setRemoteAddr("127.0.0.2");req.setParameter("email","user@student.uns.ac.id");
            var res=new MockHttpServletResponse();filter.doFilter(req,res,new MockFilterChain());
            assertThat(res.getStatus()).isEqualTo(i<5?200:429);
            if(i==5)assertThat(res.getHeader("Retry-After")).isEqualTo("60");
        }
    }
}
