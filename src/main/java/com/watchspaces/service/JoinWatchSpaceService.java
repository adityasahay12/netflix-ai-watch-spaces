
package com.watchspaces.service;

import com.watchspaces.dto.JoinWatchSpaceRequest;
import com.watchspaces.entity.User;
import com.watchspaces.entity.WatchSpace;
import com.watchspaces.entity.WatchSpaceMember;
import com.watchspaces.repository.UserRepository;
import com.watchspaces.repository.WatchSpaceMemberRepository;
import com.watchspaces.repository.WatchSpaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class JoinWatchSpaceService {

    private final WatchSpaceRepository watchSpaceRepository;
    private final WatchSpaceMemberRepository memberRepository;
    private final UserRepository userRepository;

    public JoinWatchSpaceService(
            WatchSpaceRepository watchSpaceRepository,
            WatchSpaceMemberRepository memberRepository,
            UserRepository userRepository) {
        this.watchSpaceRepository = watchSpaceRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WatchSpaceMember joinWatchSpace(
            JoinWatchSpaceRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        WatchSpace watchSpace = watchSpaceRepository
                .findByInviteCode(request.getInviteCode().trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invalid invite code"));

        if (!"ACTIVE".equals(watchSpace.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Watch Space is not active");
        }

        if (watchSpace.getHost().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Host is already a member");
        }

        if (memberRepository.existsByWatchSpace_IdAndUser_Id(
                watchSpace.getId(), user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "User has already joined this Watch Space");
        }

        WatchSpaceMember member = new WatchSpaceMember();
        member.setWatchSpace(watchSpace);
        member.setUser(user);

        return memberRepository.save(member);
    }
}