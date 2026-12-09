package com.spring.app.admin.km.user.domain;


import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data                 // lombok 에서 사용하는 @Data 어노테이션은 @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 를 모두 합쳐놓은 것이다.
@AllArgsConstructor   // MemberDTO 의 모든 필드가 들어있는 파라미터가 있는 생성자를 만들겠다는 것이다.
@NoArgsConstructor    // MemberDTO 의 기본생성자를 만들겠다는 것이다.
@Builder              // 생성자 대신, 필요한 값만 선택해서 체이닝 방식으로 객체를 만들 수 있게 해주는 것.
public class UserDTO {

	private Long userseq;
	
	private String social_userid;
	
	private String userid;
	
	private String name;
	
	private String nickname;
	
	private String email;

	private String mobile;
	
	private Integer email_checked;

	private String summary;

	private String profile_orgfilename;

	private String profile_sysfilename;
	
	private List<String> authorities;      // 권한
}
