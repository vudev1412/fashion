package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.fashion.backend_service.model.Role;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.ReqLoginDTO;
import vn.fashion.backend_service.model.response.ResLoginDTO;
import vn.fashion.backend_service.service.RefreshTokenService;
import vn.fashion.backend_service.service.UserService;
import vn.fashion.backend_service.util.SecurityUtil;
import vn.fashion.backend_service.util.annotation.ApiMessage;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class AuthController {
    @Value("${lhv.jwt.refresh-token-validity-in-seconds}")
    private long refreshTokenExpiration;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final SecurityUtil securityUtil;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    @PostMapping("/auth/login")
    @ApiMessage("Login success")
    public ResponseEntity<ResLoginDTO> login(@Valid @RequestBody ReqLoginDTO loginDTO){
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

        // Xác thực người dùng
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);

        // Set thông tin người dùng đăng nhập vào context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User userCurr = this.userService.getUserByUserName(loginDTO.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        ResLoginDTO res = new ResLoginDTO();
        List<String> roles = userCurr.getUserRoles()
                .stream()
                .map(userRole -> userRole.getRole().getName())
                .collect(Collectors.toList());
        ResLoginDTO.UserLogin userLogin = new ResLoginDTO.UserLogin(
                userCurr.getId(),
                userCurr.getEmail(),
                userCurr.getName(),
                roles,
                userCurr.getPhone()
        );
        res.setUserLogin(userLogin);
        String accessToken = this.securityUtil.createAccessToken(userCurr.getEmail(), res);
        res.setAccessToken(accessToken);

        String refresh_token = this.securityUtil.createRefreshToken(userCurr.getEmail(), res);

        this.refreshTokenService.saveRefreshToken(
                refresh_token,
                userCurr,
                "web"
        );
        ResponseCookie responseCookie = ResponseCookie
                .from("refresh_token", refresh_token)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(refreshTokenExpiration)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, responseCookie.toString())
                .body(res);

    }
}
