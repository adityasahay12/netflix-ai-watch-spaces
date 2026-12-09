
package com.watchspaces.config;

import com.watchspaces.entity.User;
import com.watchspaces.entity.WatchSpace;
import com.watchspaces.repository.UserRepository;
import com.watchspaces.repository.WatchSpaceMemberRepository;
import com.watchspaces.repository.WatchSpaceRepository;
import com.watchspaces.service.JwtService;

import io.jsonwebtoken.Claims;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final WatchSpaceRepository watchSpaceRepository;
    private final WatchSpaceMemberRepository memberRepository;

    public WebSocketAuthInterceptor(
            JwtService jwtService,
            UserRepository userRepository,
            WatchSpaceRepository watchSpaceRepository,
            WatchSpaceMemberRepository memberRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.watchSpaceRepository = watchSpaceRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(
                message, StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String token = accessor.getFirstNativeHeader("Authorization");

            if (token == null || !token.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing JWT token");
            }

            Claims claims = jwtService.parseClaims(token.substring(7));

            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            if (email == null || role == null) {
                throw new IllegalArgumentException("Invalid JWT claims");
            }

            accessor.setUser(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))));
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {

            String destination = accessor.getDestination();

            if (destination != null &&
                    destination.matches("/topic/watch-spaces/\\d+/playback")) {

                if (accessor.getUser() == null) {
                    throw new IllegalArgumentException("Authentication required");
                }

                String email = accessor.getUser().getName();

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));

                Long watchSpaceId = Long.parseLong(
                        destination.split("/")[3]);

                WatchSpace room = watchSpaceRepository.findById(watchSpaceId)
                        .orElseThrow(() -> new IllegalArgumentException("Watch Space not found"));

                boolean isHost = room.getHost().getId().equals(user.getId());

                boolean isMember = memberRepository.existsByWatchSpace_IdAndUser_Id(
                        watchSpaceId, user.getId());

                if (!isHost && !isMember) {
                    throw new IllegalArgumentException(
                            "You are not a member of this Watch Space");
                }
            }
        }

        return message;
    }
}
