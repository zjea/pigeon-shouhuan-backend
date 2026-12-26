

package io.renren.modules.app.utils;

import com.alibaba.druid.util.StringUtils;
import io.jsonwebtoken.*;
import io.renren.common.exception.RRException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * jwt工具类
 *
 * @author Mark sunlightcs@gmail.com
 */
@ConfigurationProperties(prefix = "renren.jwt")
@Component
public class JwtUtils {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private static String secret;
    private long expire;
    private String header;

    public static Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("token");
        if(token == null){
            throw new RRException("token无效或已过期",401);
        }
        try {
            // 解析JWT字符串并验证签名
            Claims claims = Jwts.parser()
                    .setSigningKey(secret) // 设置签名密钥，与生成token时一致
                    .parseClaimsJws(token) // 解析token
                    .getBody(); // 获取token的内容

            // 从subject中获取userId的字符串表示
            Long userIdStr = (Long) claims.get("userId");
            // 将字符串转换回long类型
//            return Long.parseLong(userIdStr);
            return userIdStr;
        } catch (SignatureException e) {
            // 如果签名不匹配，则抛出异常
            e.printStackTrace();
            // 在这里你可以抛出自定义异常或返回一个错误标识
            throw new RRException("token无效或已过期",401);
        } catch (Exception e) {
            // 捕获其他可能的异常，比如token过期、格式错误等
            e.printStackTrace();
            // 在这里你可以抛出自定义异常或返回一个错误标识
            throw new RRException("token无效或已过期",401);
        }
    }

//    /**
//     * 生成jwt token 原始
//     */
//    public String generateToken(long userId) {
//        Date nowDate = new Date();
//        //过期时间
//        Date expireDate = new Date(nowDate.getTime() + expire * 1000);
//
//        return Jwts.builder()
//                .setHeaderParam("typ", "JWT")
//                .setSubject(userId+"")
//                .setIssuedAt(nowDate)
//                .setExpiration(expireDate)
//                .signWith(SignatureAlgorithm.HS512, secret)
//                .compact();
//    }
    /**
     * 生成jwt token 原始
     */
    public String generateToken(long userId, long roleId) {
        //根据Jwt规则构建JwtToken字符串
        String JwtToken = Jwts.builder()
                .setHeaderParam("typ", "JWT")
                //使用什么方式构建密钥
                .setHeaderParam("alg", "HS256")
                .setSubject("pigeon-user")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expire * 1000))
                .claim("userId", userId)
                .claim("roleId", roleId)
                //.claim("name", nickname)
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();

        return JwtToken;
    }


    /**
     * 解析token
     * @param token
     * @return
     */
    public Claims getClaimByToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        }catch (Exception e){
            logger.debug("validate is token error ", e);
            return null;
        }
    }

    /**
     * token是否过期
     * @return  true：过期
     */
    public boolean isTokenExpired(Date expiration) {
        return expiration.before(new Date());
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpire() {
        return expire;
    }

    public void setExpire(long expire) {
        this.expire = expire;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }
}
