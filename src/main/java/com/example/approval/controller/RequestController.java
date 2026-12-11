package com.example.approval.controller;
import com.example.approval.dto.common.*;
import com.example.approval.dto.request.*;
import com.example.approval.model.enums.*;
import com.example.approval.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/requests")
public class RequestController {
 private static final String HEADER="X-User-Id";
 private final RequestService service;
 public RequestController(RequestService service){this.service=service;}
 @PostMapping public ResponseEntity<ApiResponse<RequestResponseDto>> create(@Valid @RequestBody CreateRequestDto d,@RequestHeader(HEADER) String uid){return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Request created",service.create(d,uid)));}
 @GetMapping public ApiResponse<PageResponseDto<RequestResponseDto>> search(@RequestParam(required=false) RequestStatus status,@RequestParam(required=false) RequestPriority priority,@RequestParam(required=false) RequestCategory category,@RequestParam(required=false) String createdByUserId,@RequestParam(required=false) String assignedReviewerId,@RequestParam(defaultValue="0") Integer page,@RequestParam(defaultValue="20") Integer size,@RequestHeader(HEADER) String uid){return ApiResponse.success("Requests fetched",service.search(new RequestSearchDto(status,priority,category,createdByUserId,assignedReviewerId,page,size),uid));}
 @GetMapping("/by-user/{userId}") public ApiResponse<PageResponseDto<RequestResponseDto>> byUser(@PathVariable String userId,@RequestParam(defaultValue="0") Integer page,@RequestParam(defaultValue="20") Integer size,@RequestHeader(HEADER) String uid){return ApiResponse.success("User requests fetched",service.byUser(userId,uid,page,size));}
 @GetMapping("/{id}") public ApiResponse<RequestResponseDto> get(@PathVariable String id,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request fetched",service.getDto(id,uid));}
 @PutMapping("/{id}") public ApiResponse<RequestResponseDto> update(@PathVariable String id,@Valid @RequestBody UpdateRequestDto d,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request updated",service.update(id,d,uid));}
 @PostMapping("/{id}/submit") public ApiResponse<RequestResponseDto> submit(@PathVariable String id,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request submitted",service.submit(id,uid));}
 @PatchMapping("/{id}/assign/{reviewerId}") public ApiResponse<RequestResponseDto> assign(@PathVariable String id,@PathVariable String reviewerId,@RequestHeader(HEADER) String uid){return ApiResponse.success("Reviewer assigned",service.assign(id,reviewerId,uid));}
 @PostMapping("/{id}/approve") public ApiResponse<RequestResponseDto> approve(@PathVariable String id,@Valid @RequestBody(required=false) RequestDecisionDto d,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request approved",service.decide(id,d,uid,true));}
 @PostMapping("/{id}/reject") public ApiResponse<RequestResponseDto> reject(@PathVariable String id,@Valid @RequestBody(required=false) RequestDecisionDto d,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request rejected",service.decide(id,d,uid,false));}
 @PostMapping("/{id}/escalate") public ApiResponse<RequestResponseDto> escalate(@PathVariable String id,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request escalated",service.escalate(id,uid));}
 @PostMapping("/{id}/close") public ApiResponse<RequestResponseDto> close(@PathVariable String id,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request closed",service.close(id,uid));}
 @PostMapping("/{id}/archive") public ApiResponse<RequestResponseDto> archive(@PathVariable String id,@RequestHeader(HEADER) String uid){return ApiResponse.success("Request archived",service.archive(id,uid));}
 @DeleteMapping("/{id}") public ApiResponse<String> delete(@PathVariable String id,@RequestHeader(HEADER) String uid){service.softDelete(id,uid);return ApiResponse.success("Request soft-deleted",id);}
}
