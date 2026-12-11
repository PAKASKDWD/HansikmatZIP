<<<<<<< HEAD
<<<<<<< HEAD
package com.spring.app.user.qna.jungyj.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.qna.jungyj.domain.QnaDTO;
import com.spring.app.user.qna.jungyj.service.UserQnaService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/qna/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class UserQnaController {

	private final UserQnaService userQnaService;
	
	@GetMapping("register")
	public ModelAndView register(ModelAndView mav) {
		
		mav.setViewName("jungyj/qna/userqnaregister");
		//  src/main/resources/templates/admin/jungyj/qna/userqnaregister.html 페이지를 만들어야 한다.
		
		return mav;
	}
	
	@PreAuthorize("isAuthenticated()")
	@PostMapping("register")
	public ModelAndView register(ModelAndView mav,
			                     @RequestParam("files") List<MultipartFile> files,
			                     QnaDTO qnaDto,
			                     @AuthenticationPrincipal CustomUserDetails_kth userDetails) {
/*
		System.out.println("~~~ 확인용 qnaDto: " + qnaDto.toString());
		// ~~~ 확인용 qnaDto: QnaDTO(qnaseq=null, fk_userseq=null, qna_subject=테스트입니다., qna_content=문의사항등록테스트, qna_status=null, answer=null, answer_date=null, question_date=null, nickname=null)
		System.out.println("~~~ 확인용 첫 번째 파일: " + files.get(0).getOriginalFilename());
		System.out.println("~~~ 확인용 두 번째 파일: " + files.get(1).getOriginalFilename());
		~~~ 확인용 첫 번째 파일: 001.png
		~~~ 확인용 두 번째 파일: 002.png
*/		

		// 현재 로그인 기능은 구현되어 있지 않기에 회원 번호 강제로 삽입
        if (userDetails != null) { // 로그인 한 경우 
            qnaDto.setFk_userseq((int)userDetails.getUserseq());
         }
        
		try {
			userQnaService.qnaRegister(qnaDto, files);
			mav.setViewName("redirect:/qna/list");
		} catch(Exception e) {
			e.printStackTrace();
			mav.setViewName("redirect:/qna/register"); // 실패 시 다시 등록 폼이나 에러 페이지로 이동
		}
		return mav;	
	}
	
	@PreAuthorize("isAuthenticated()")
	@GetMapping("list")
	public String list(Model model,
	                   @RequestParam(value="pageno",    defaultValue="1") int currentShowPageNo, /* 현재 페이지번호 */   
	                   HttpServletRequest request,
	                   @AuthenticationPrincipal CustomUserDetails_kth userDetails) {
		
		// 원래 userseq 도 같인 넘겨줘야 함
		// 여기선 임시로 작성해 두겠음
		int userseq = 0;
        if (userDetails != null) { // 로그인 한 경우 
        	userseq = ((int)userDetails.getUserseq());
        }
        
		int sizePerPage = 5;
		
		// Service에서 Map으로 한 번에 받아오기
		Map<String, Object> resultMap = userQnaService.getPageQna(userseq, currentShowPageNo, sizePerPage);
		
		int correctedPageNo = (int) resultMap.get("currentShowPageNo");
		int totalPage = (int) resultMap.get("totalPage");
		
		// 페이지바 만들기
		int blockSize = 10;
		int loop = 1;
		int pageno = ((correctedPageNo - 1) / blockSize) * blockSize + 1;
		
		String url = request.getContextPath() + "/qna/list";
	    StringBuilder pageBar = new StringBuilder("<ul class='pagination justify-content-center'>");

	    if (pageno != 1) {
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=1'>&laquo;</a></li>");
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno - 1).append("'>&lsaquo;</a></li>");
	    }

	    while (!(loop > blockSize || pageno > totalPage)) {
	        if (pageno == correctedPageNo) {
	            pageBar.append("<li class='page-item active'><span class='page-link'>").append(pageno).append("</span></li>");
	        } else {
	            pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno).append("'>").append(pageno).append("</a></li>");
	        }
	        loop++;
	        pageno++;
	    }

	    if (pageno <= totalPage) {
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno).append("'>&rsaquo;</a></li>");
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(totalPage).append("'>&raquo;</a></li>");
	    }

	    pageBar.append("</ul>");

	    // Model에 담기
	    model.addAttribute("qnaDtoList", resultMap.get("qnaList"));
	    model.addAttribute("pageBar", pageBar.toString());
	    model.addAttribute("totalDataCount", resultMap.get("totalDataCount"));
	    model.addAttribute("currentShowPageNo", correctedPageNo);
	    model.addAttribute("sizePerPage", sizePerPage);
		
		
		return "jungyj/qna/userqnalist";
		//  src/main/resources/templates/admin/jungyj/qna/userqnalist.html 페이지를 만들어야 한다.
	}
}
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
package com.spring.app.user.qna.jungyj.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.qna.jungyj.domain.QnaDTO;
import com.spring.app.user.qna.jungyj.service.UserQnaService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/qna/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class UserQnaController {

	private final UserQnaService userQnaService;
	
	@GetMapping("register")
	public ModelAndView register(ModelAndView mav) {
		
		mav.setViewName("jungyj/qna/userqnaregister");
		//  src/main/resources/templates/admin/jungyj/qna/userqnaregister.html 페이지를 만들어야 한다.
		
		return mav;
	}
	
	@PreAuthorize("isAuthenticated()")
	@PostMapping("register")
	public ModelAndView register(ModelAndView mav,
			                     @RequestParam("files") List<MultipartFile> files,
			                     QnaDTO qnaDto,
			                     @AuthenticationPrincipal CustomUserDetails_kth userDetails) {
/*
		System.out.println("~~~ 확인용 qnaDto: " + qnaDto.toString());
		// ~~~ 확인용 qnaDto: QnaDTO(qnaseq=null, fk_userseq=null, qna_subject=테스트입니다., qna_content=문의사항등록테스트, qna_status=null, answer=null, answer_date=null, question_date=null, nickname=null)
		System.out.println("~~~ 확인용 첫 번째 파일: " + files.get(0).getOriginalFilename());
		System.out.println("~~~ 확인용 두 번째 파일: " + files.get(1).getOriginalFilename());
		~~~ 확인용 첫 번째 파일: 001.png
		~~~ 확인용 두 번째 파일: 002.png
*/		

		// 현재 로그인 기능은 구현되어 있지 않기에 회원 번호 강제로 삽입
        if (userDetails != null) { // 로그인 한 경우 
            qnaDto.setFk_userseq((int)userDetails.getUserseq());
         }
        
		try {
			userQnaService.qnaRegister(qnaDto, files);
			mav.setViewName("redirect:/qna/list");
		} catch(Exception e) {
			e.printStackTrace();
			mav.setViewName("redirect:/qna/register"); // 실패 시 다시 등록 폼이나 에러 페이지로 이동
		}
		return mav;	
	}
	
	@PreAuthorize("isAuthenticated()")
	@GetMapping("list")
	public String list(Model model,
	                   @RequestParam(value="pageno",    defaultValue="1") int currentShowPageNo, /* 현재 페이지번호 */   
	                   HttpServletRequest request,
	                   @AuthenticationPrincipal CustomUserDetails_kth userDetails) {
		
		// 원래 userseq 도 같인 넘겨줘야 함
		// 여기선 임시로 작성해 두겠음
		int userseq = 0;
        if (userDetails != null) { // 로그인 한 경우 
        	userseq = ((int)userDetails.getUserseq());
        }
        
		int sizePerPage = 5;
		
		// Service에서 Map으로 한 번에 받아오기
		Map<String, Object> resultMap = userQnaService.getPageQna(userseq, currentShowPageNo, sizePerPage);
		
		int correctedPageNo = (int) resultMap.get("currentShowPageNo");
		int totalPage = (int) resultMap.get("totalPage");
		
		// 페이지바 만들기
		int blockSize = 10;
		int loop = 1;
		int pageno = ((correctedPageNo - 1) / blockSize) * blockSize + 1;
		
		String url = request.getContextPath() + "/qna/list";
	    StringBuilder pageBar = new StringBuilder("<ul class='pagination justify-content-center'>");

	    if (pageno != 1) {
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=1'>&laquo;</a></li>");
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno - 1).append("'>&lsaquo;</a></li>");
	    }

	    while (!(loop > blockSize || pageno > totalPage)) {
	        if (pageno == correctedPageNo) {
	            pageBar.append("<li class='page-item active'><span class='page-link'>").append(pageno).append("</span></li>");
	        } else {
	            pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno).append("'>").append(pageno).append("</a></li>");
	        }
	        loop++;
	        pageno++;
	    }

	    if (pageno <= totalPage) {
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(pageno).append("'>&rsaquo;</a></li>");
	        pageBar.append("<li class='page-item'><a class='page-link' href='").append(url).append("?pageno=").append(totalPage).append("'>&raquo;</a></li>");
	    }

	    pageBar.append("</ul>");

	    // Model에 담기
	    model.addAttribute("qnaDtoList", resultMap.get("qnaList"));
	    model.addAttribute("pageBar", pageBar.toString());
	    model.addAttribute("totalDataCount", resultMap.get("totalDataCount"));
	    model.addAttribute("currentShowPageNo", correctedPageNo);
	    model.addAttribute("sizePerPage", sizePerPage);
		
		
		return "jungyj/qna/userqnalist";
		//  src/main/resources/templates/admin/jungyj/qna/userqnalist.html 페이지를 만들어야 한다.
	}
}
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
