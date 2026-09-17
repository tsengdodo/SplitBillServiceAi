package com.splitbill.service;

import com.splitbill.dto.GroupCreateRequest;
import com.splitbill.dto.GroupResponse;
import com.splitbill.dto.MemberCreateRequest;
import com.splitbill.dto.MemberResponse;
import com.splitbill.entity.Group;
import com.splitbill.entity.Member;
import com.splitbill.exception.ResourceNotFoundException;
import com.splitbill.repository.GroupRepository;
import com.splitbill.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final MemberRepository memberRepository;

    public GroupResponse createGroup(GroupCreateRequest request) {
        Group group = new Group(request.name());
        for (String memberName : request.memberNames()) {
            group.getMembers().add(new Member(memberName, group));
        }
        Group saved = groupRepository.save(group);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<GroupResponse> listGroups() {
        return groupRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public GroupResponse getGroup(Long groupId) {
        return toResponse(findGroupOrThrow(groupId));
    }

    public MemberResponse addMember(Long groupId, MemberCreateRequest request) {
        Group group = findGroupOrThrow(groupId);
        Member member = memberRepository.save(new Member(request.name(), group));
        return new MemberResponse(member.getId(), member.getName());
    }

    @Transactional(readOnly = true)
    public Group findGroupOrThrow(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到群組 id=" + groupId));
    }

    private GroupResponse toResponse(Group group) {
        List<MemberResponse> members = group.getMembers().stream()
                .map(m -> new MemberResponse(m.getId(), m.getName()))
                .toList();
        return new GroupResponse(group.getId(), group.getName(), group.getCreatedAt(), members);
    }
}
