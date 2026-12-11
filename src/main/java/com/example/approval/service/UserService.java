package com.example.approval.service;
import com.example.approval.dto.common.PageResponseDto;
import com.example.approval.dto.user.*;
import com.example.approval.exception.*;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.model.User;
import com.example.approval.repository.UserRepository;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class UserService {
 private final UserRepository users;
 public UserService(UserRepository users){this.users=users;}
 public UserResponseDto create(CreateUserRequestDto d){
  if(users.existsByEmailIgnoreCase(d.email().trim()))throw new BadRequestException("Email is already registered");
  Instant now=Instant.now(); User u=new User();u.setName(d.name().trim());u.setEmail(d.email().trim().toLowerCase());u.setRole(d.role());u.setActive(true);u.setActiveRequestCount(0);u.setCreatedAt(now);u.setUpdatedAt(now);
  return DtoMapper.user(users.save(u));
 }
 public User get(String id){return users.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found"));}
 public PageResponseDto<UserResponseDto> list(Integer page,Integer size){
  int p=Math.max(0,page==null?0:page),n=Math.min(100,Math.max(1,size==null?20:size));
  List<UserResponseDto> all=users.findAll().stream().sorted(Comparator.comparing(User::getName,Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).map(DtoMapper::user).toList();
  int from=Math.min(p*n,all.size()),to=Math.min(from+n,all.size()),pages=(int)Math.ceil((double)all.size()/n);
  return new PageResponseDto<>(all.subList(from,to),p,n,all.size(),pages,p>=Math.max(0,pages-1));
 }
 public UserResponseDto update(String id,UpdateUserRequestDto d){
  User u=get(id);users.findByEmailIgnoreCase(d.email().trim()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new BadRequestException("Email is already in use");});
  u.setName(d.name().trim());u.setEmail(d.email().trim().toLowerCase());u.setUpdatedAt(Instant.now());return DtoMapper.user(users.save(u));
 }
 public UserResponseDto active(String id,UpdateUserStatusDto d){User u=get(id);u.setActive(d.active());u.setUpdatedAt(Instant.now());return DtoMapper.user(users.save(u));}
}
