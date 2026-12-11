package com.example.approval.service;
import com.example.approval.dto.common.PageResponseDto;
import com.example.approval.dto.request.*;
import com.example.approval.exception.*;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.model.*;
import com.example.approval.model.enums.*;
import com.example.approval.repository.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
@Service
public class RequestService {
 private static final Duration SLA=Duration.ofDays(3);
 private final RequestRepository requests; private final UserRepository users; private final RequestNumberService numbers;
 public RequestService(RequestRepository r,UserRepository u,RequestNumberService n){requests=r;users=u;numbers=n;}
 public RequestResponseDto create(CreateRequestDto d,String uid){
  User u=activeUser(uid);Instant now=Instant.now();ApprovalRequest r=new ApprovalRequest();r.setRequestNo(numbers.next());r.setTitle(d.title());r.setDescription(d.description());r.setCategory(d.category());r.setPriority(d.priority());r.setStatus(RequestStatus.DRAFT);r.setCreatedBy(new ApprovalRequest.UserSnapshot(u.getId(),u.getName()));r.setHistory(new ArrayList<>());r.setCreatedAt(now);r.setUpdatedAt(now);addHistory(r,"CREATED",null,u,null);return DtoMapper.request(requests.save(r));
 }
 public RequestResponseDto update(String id,UpdateRequestDto d,String uid){User u=activeUser(uid);ApprovalRequest r=find(id);creator(r,u,"Only the creator can update this request");status(r,"Only DRAFT requests can be updated",RequestStatus.DRAFT);r.setTitle(d.title());r.setDescription(d.description());r.setCategory(d.category());r.setPriority(d.priority());touch(r);return DtoMapper.request(requests.save(r));}
 public RequestResponseDto getDto(String id,String uid){User u=activeUser(uid);ApprovalRequest r=find(id);if(u.getRole()==Role.USER&&!isCreator(r,u))throw new ForbiddenException("Cannot view another user's request");return DtoMapper.request(r);}
 public RequestResponseDto submit(String id,String uid){User u=activeUser(uid);ApprovalRequest r=find(id);creator(r,u,"Only the creator can submit");status(r,"Only DRAFT requests can be submitted",RequestStatus.DRAFT);Instant now=Instant.now();RequestStatus old=r.getStatus();r.setStatus(RequestStatus.PENDING);r.setSubmittedAt(now);r.setSla(new ApprovalRequest.SlaInfo(now.plus(SLA),false,null));addHistory(r,"SUBMITTED",old,u,null);return DtoMapper.request(requests.save(r));}
 public RequestResponseDto assign(String id,String reviewerId,String uid){User admin=activeUser(uid);role(admin,Role.ADMIN);User reviewer=activeUser(reviewerId);if(reviewer.getRole()!=Role.REVIEWER)throw new BadRequestException("Assignee must have REVIEWER role");ApprovalRequest r=find(id);r.setAssignedReviewer(new ApprovalRequest.UserSnapshot(reviewer.getId(),reviewer.getName()));addHistory(r,"ASSIGNED",r.getStatus(),admin,"Assigned to "+reviewer.getName());return DtoMapper.request(requests.save(r));}
 public RequestResponseDto decide(String id,RequestDecisionDto d,String uid,boolean approve){User u=activeUser(uid);role(u,Role.ADMIN,Role.REVIEWER);ApprovalRequest r=find(id);status(r,"Only PENDING or ESCALATED requests can be decided",RequestStatus.PENDING,RequestStatus.ESCALATED);assigned(r,u);String outcome=approve?"APPROVED":"REJECTED",reason=d==null?null:d.reason();RequestStatus old=r.getStatus();r.setStatus(approve?RequestStatus.APPROVED:RequestStatus.REJECTED);r.setDecision(new ApprovalRequest.Decision(outcome,actor(u),reason,Instant.now()));addHistory(r,outcome,old,u,reason);return DtoMapper.request(requests.save(r));}
 public RequestResponseDto escalate(String id,String uid){User u=activeUser(uid);role(u,Role.ADMIN,Role.REVIEWER);ApprovalRequest r=find(id);status(r,"Only PENDING requests can be escalated",RequestStatus.PENDING);assigned(r,u);if(r.getSla()==null||r.getSla().getDueAt()==null||r.getSla().getDueAt().isAfter(Instant.now()))throw new BadRequestException("SLA deadline has not passed");Instant now=Instant.now();RequestStatus old=r.getStatus();r.setStatus(RequestStatus.ESCALATED);r.setEscalatedAt(now);r.getSla().setBreached(true);r.getSla().setBreachedAt(now);addHistory(r,"ESCALATED",old,u,"SLA breached");return DtoMapper.request(requests.save(r));}
 public RequestResponseDto close(String id,String uid){User u=activeUser(uid);role(u,Role.ADMIN);ApprovalRequest r=find(id);status(r,"Only APPROVED or REJECTED requests can be closed",RequestStatus.APPROVED,RequestStatus.REJECTED);RequestStatus old=r.getStatus();r.setStatus(RequestStatus.CLOSED);r.setClosedAt(Instant.now());addHistory(r,"CLOSED",old,u,null);return DtoMapper.request(requests.save(r));}
 public RequestResponseDto archive(String id,String uid){User u=activeUser(uid);role(u,Role.ADMIN);ApprovalRequest r=find(id);status(r,"Only CLOSED requests can be archived",RequestStatus.CLOSED);if(Boolean.TRUE.equals(r.getArchived()))throw new BadRequestException("Request is already archived");r.setArchived(true);r.setArchivedAt(Instant.now());addHistory(r,"ARCHIVED",r.getStatus(),u,null);return DtoMapper.request(requests.save(r));}
 public void softDelete(String id,String uid){User u=activeUser(uid);ApprovalRequest r=find(id);status(r,"Only DRAFT requests can be deleted",RequestStatus.DRAFT);if(u.getRole()!=Role.ADMIN&&!isCreator(r,u))throw new ForbiddenException("Only the creator or an admin may delete this DRAFT request");r.setDeleted(true);r.setDeletedAt(Instant.now());addHistory(r,"DELETED",r.getStatus(),u,"Soft deleted");requests.save(r);}
 public PageResponseDto<RequestResponseDto> search(RequestSearchDto f,String uid){
  User u=activeUser(uid);Stream<ApprovalRequest>s=requests.findAll().stream().filter(r->!Boolean.TRUE.equals(r.getDeleted()));
  if(u.getRole()==Role.USER)s=s.filter(r->isCreator(r,u));else if(f.createdByUserId()!=null)s=s.filter(r->r.getCreatedBy()!=null&&f.createdByUserId().equals(r.getCreatedBy().getUserId()));
  if(f.status()!=null)s=s.filter(r->r.getStatus()==f.status());if(f.priority()!=null)s=s.filter(r->r.getPriority()==f.priority());if(f.category()!=null)s=s.filter(r->r.getCategory()==f.category());
  if(f.assignedReviewerId()!=null)s=s.filter(r->r.getAssignedReviewer()!=null&&f.assignedReviewerId().equals(r.getAssignedReviewer().getUserId()));return page(s,f.page(),f.size());
 }
 public PageResponseDto<RequestResponseDto> byUser(String target,String uid,Integer p,Integer n){User caller=activeUser(uid);if(caller.getRole()==Role.USER&&!caller.getId().equals(target))throw new ForbiddenException("Cannot view another user's requests");return page(requests.findAll().stream().filter(r->!Boolean.TRUE.equals(r.getDeleted())).filter(r->r.getCreatedBy()!=null&&target.equals(r.getCreatedBy().getUserId())),p,n);}
 private PageResponseDto<RequestResponseDto> page(Stream<ApprovalRequest>s,Integer page,Integer size){int p=page==null?0:Math.max(0,page),n=size==null?20:Math.min(100,Math.max(1,size));List<ApprovalRequest>a=s.sorted(Comparator.comparing(ApprovalRequest::getCreatedAt,Comparator.nullsLast(Comparator.reverseOrder()))).toList();int from=Math.min(p*n,a.size()),to=Math.min(from+n,a.size()),pages=(int)Math.ceil((double)a.size()/n);return new PageResponseDto<>(a.subList(from,to).stream().map(DtoMapper::request).toList(),p,n,a.size(),pages,p>=Math.max(0,pages-1));}
 private User activeUser(String id){User u=users.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found"));if(!Boolean.TRUE.equals(u.getActive()))throw new ForbiddenException("User is inactive");return u;}
 private ApprovalRequest find(String id){ApprovalRequest r=requests.findById(id).orElseThrow(()->new ResourceNotFoundException("Request not found"));if(Boolean.TRUE.equals(r.getDeleted()))throw new ResourceNotFoundException("Request not found");return r;}
 private boolean isCreator(ApprovalRequest r,User u){return r.getCreatedBy()!=null&&u.getId().equals(r.getCreatedBy().getUserId());}
 private void creator(ApprovalRequest r,User u,String m){if(!isCreator(r,u))throw new ForbiddenException(m);}
 private void role(User u,Role...allowed){for(Role x:allowed)if(u.getRole()==x)return;throw new ForbiddenException(allowed.length==1?allowed[0]+" role required":"Reviewer or admin role required");}
 private void status(ApprovalRequest r,String m,RequestStatus...allowed){for(RequestStatus x:allowed)if(r.getStatus()==x)return;throw new BadRequestException(m);}
 private void assigned(ApprovalRequest r,User u){if(r.getAssignedReviewer()!=null&&u.getRole()!=Role.ADMIN&&!u.getId().equals(r.getAssignedReviewer().getUserId()))throw new ForbiddenException("Request is assigned to another reviewer");}
 private ApprovalRequest.DecisionActor actor(User u){return new ApprovalRequest.DecisionActor(u.getId(),u.getName(),u.getRole().name());}
 private void addHistory(ApprovalRequest r,String action,RequestStatus from,User u,String remarks){if(r.getHistory()==null)r.setHistory(new ArrayList<>());r.getHistory().add(new ApprovalRequest.HistoryEntry(action,from,r.getStatus(),actor(u),remarks,Instant.now()));touch(r);}
 private void touch(ApprovalRequest r){r.setUpdatedAt(Instant.now());r.setVersion(Objects.requireNonNullElse(r.getVersion(),0L)+1);}
}
