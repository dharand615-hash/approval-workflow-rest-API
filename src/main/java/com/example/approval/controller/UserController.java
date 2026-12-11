package com.example.approval.controller;
import com.example.approval.dto.common.*;
import com.example.approval.dto.user.*;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/users")
public class UserController {
 private final UserService service;
 public UserController(UserService service){this.service=service;}
 @PostMapping public ResponseEntity<ApiResponse<UserResponseDto>> create(@Valid @RequestBody CreateUserRequestDto d){return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("User created",service.create(d)));}
 @GetMapping public ApiResponse<PageResponseDto<UserResponseDto>> list(@RequestParam(defaultValue="0") Integer page,@RequestParam(defaultValue="20") Integer size){return ApiResponse.success("Users fetched",service.list(page,size));}
 @GetMapping("/{id}") public ApiResponse<UserResponseDto> get(@PathVariable String id){return ApiResponse.success("User fetched",DtoMapper.user(service.get(id)));}
 @PutMapping("/{id}") public ApiResponse<UserResponseDto> update(@PathVariable String id,@Valid @RequestBody UpdateUserRequestDto d){return ApiResponse.success("User updated",service.update(id,d));}
 @PatchMapping("/{id}/active") public ApiResponse<UserResponseDto> active(@PathVariable String id,@Valid @RequestBody UpdateUserStatusDto d){return ApiResponse.success("User status updated",service.active(id,d));}
}
