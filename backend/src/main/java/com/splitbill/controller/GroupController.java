package com.splitbill.controller;

import com.splitbill.dto.GroupCreateRequest;
import com.splitbill.dto.GroupResponse;
import com.splitbill.dto.MemberCreateRequest;
import com.splitbill.dto.MemberResponse;
import com.splitbill.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@Valid @RequestBody GroupCreateRequest request) {
        return groupService.createGroup(request);
    }

    @GetMapping
    public List<GroupResponse> listGroups() {
        return groupService.listGroups();
    }

    @GetMapping("/{groupId}")
    public GroupResponse getGroup(@PathVariable Long groupId) {
        return groupService.getGroup(groupId);
    }

    @PostMapping("/{groupId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse addMember(@PathVariable Long groupId, @Valid @RequestBody MemberCreateRequest request) {
        return groupService.addMember(groupId, request);
    }
}
