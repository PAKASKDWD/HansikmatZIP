package com.spring.app.config;

import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.simple.JdbcClient;

import jakarta.annotation.PostConstruct;

/*
 ▣ PG VectorStore
  - 자동으로 만들어지는 테이블(hotel_vector)의 구조
    컬럼명		: 타입		: 설명
    id			: UUID		: 문서의 고유 식별자
    content		: TEXT		: 실제 호텔 정보 텍스트
    metadata    : JSONB     : 섹션 정보, 키워드, 카테고리
    embedding :	VECTOR(768) : Gemini 모델(768차원)로 변환된 벡터 값
    
   - DBeaver 에서 확인
     SELECT * FROM hotel_vector;
 
 ▣ RAG(Retrieval-Augmented Generation) 
    - 검색 증강 생성
    - 외부 문서에서 관련 정보를 검색한 뒤, 그 정보를 바탕으로 AI가 답변하도록 하는 기술
    - RAG가 AI를 새로 학습시키는 대신, 필요한 정보를 검색해서 AI에게 제공한다는 것

 ▣ Document
   - 텍스트 데이터와 그 텍스트에 대한 메타데이터를 함께 저장하는 클래스
   - RAG 시스템에서는 문서를 임베딩하고 벡터 데이터베이스에 저장하거나, 검색 결과를 LLM에 전달할 때 사용
   - Document에는 크게 두 가지 정보가 들어간다.
     Text Content: 실제 문서 내용
      Metadata: 문서 출처, 카테고리, 파일명 등의 부가 정보
   - Document는 Spring AI에서 텍스트를 RAG 문서로 취급하고 분할·검색·저장하기 위해 사용하는 기본 데이터 객체이다.

  ▣ TokenTextSplitter
   - 긴 문서를 작은 텍스트 단위인 청크(chunk) 로 나누는 역할을 한다.
   - 나누는 이유
     임베딩 모델이 처리할 수 있는 입력 길이에 제한이 있기 때문
     문서를 적절한 크기로 나누면 검색할 때 관련된 내용을 더 세밀하게 찾을 수 있다.
     검색 결과를 LLM에 전달할 때 필요한 부분만 제공하기 쉬워진다.
*/

@Configuration
// @RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다. 
public class HotelLoader {
	
	private final VectorStore vectorStore;
	private final JdbcClient jdbcClient;

/*	
    @RequiredArgsConstructor에 의해 다음과 같은 생성자가 자동으로 만들어집니다.
    
    public HotelLoader(VectorStore vectorStore, JdbcClient jdbcClient) {
	    this.vectorStore = vectorStore;
	    this.jdbcClient = jdbcClient;
	}
	
	그런데 현재 Oracle의 dataSource에 @Primary가 지정되어 있으므로, Spring Boot에서 자동 설정한 JdbcClient가 Oracle의 DataSource를 사용합니다.
    따라서 PostgreSQL에 존재하는 hotel_vector 테이블을 Oracle에서 조회하면서 ORA-00942 오류가 발생한 것입니다.
    
    [해결책]
    1. com.spring.app.config.VectorStoreConfig.java 에서 PostgreSQL 전용 JdbcClient Bean을 생성하는 메서드를 추가합니다.
    
    // PostgreSQL 전용 JdbcClient Bean 생성
    @Bean(name = "jdbcClient_postgresql")
    public JdbcClient jdbcClient_postgresql(@Qualifier("dataSource_3") DataSource postgresDataSource) {

        return JdbcClient.create(postgresDataSource);
    }
    
    2. 위에서 @RequiredArgsConstructor 을 삭제한 후, 
       생성자 주입 (Constructor Injection)을 직접 만든다.
     
 //	@Autowired // 생성자가 오로지 하나만 있을 때에만 Spring 이 알아서 DI(의존성 주입) 해주므로 @Autowired 생략가능함(Spring Framework 4.3 부터 지원해줌).
	           // 그러나 생성자가 2개 이상 존재할 경우에는 반드시 @Autowired 를 적어야 한다.  
	public HotelLoader(VectorStore vectorStore, 
			           @Qualifier("jdbcClient_postgresql") JdbcClient jdbcClient) {
	    this.vectorStore = vectorStore;
	    this.jdbcClient = jdbcClient;
	}
    
 */
 //	@Autowired // 생성자가 오로지 하나만 있을 때에만 Spring 이 알아서 DI(의존성 주입) 해주므로 @Autowired 생략가능함(Spring Framework 4.3 부터 지원해줌).
	           // 그러나 생성자가 2개 이상 존재할 경우에는 반드시 @Autowired 를 적어야 한다.  
	public HotelLoader(VectorStore vectorStore, 
			           @Qualifier("jdbcClient_postgresql") JdbcClient jdbcClient) {
	    this.vectorStore = vectorStore;
	    this.jdbcClient = jdbcClient;
	}
	
	
	@Value("classpath:recipe.txt")
	private Resource resource;

	@PostConstruct
	public void init() throws Exception {
		Integer count = jdbcClient
							.sql("select count(*) from public.recipe_vector")
							.query(Integer.class).single();

		// System.out.println("PG VectorStore 에 저장된 데이터 갯수 = " + count);

		if (count == 0) {
			// 파일을 읽어 Document 객체로 변환
			List<Document> documents = Files.lines(resource.getFile().toPath()) // 파일을 한 줄씩 읽어 Stream<String>으로 만든다.
					.map(Document::new)		// 각 문자열을 Spring AI의 Document 객체로 변환
					.collect(Collectors.toList()); // 변환한 문서를 List<Document>에 모은다.

			// TokenTextSplitter로 문서 분할
			TextSplitter textSplitter = TokenTextSplitter.builder().build();
			/*
			   // 청크 크기 등을 직접 설정
				TextSplitter textSplitter = TokenTextSplitter.builder()
					.withChunkSize(800)
					.withMinChunkSizeChars(350)
					.withMinChunkLengthToEmbed(5)
					.withMaxNumChunks(10000)
					.withKeepSeparator(true)
					.build();
			 */
			
			// 분할한 문서를 벡터 저장소에 저장
			for (Document document : documents) {
				List<Document> splitteddocs = textSplitter.split(document); // 원본 문서 하나를 여러 청크로 분할
				// System.out.println("before adding document: " + document.getFormattedContent());

				vectorStore.add(splitteddocs); // 임베딩해서 분할한 문서들을 벡터 저장소에 추가
				// System.out.println("Added document: " + document.getFormattedContent());

				Thread.sleep(1000);
			}

			// System.out.println("Application is ready to Serve the Requests");
		}
	}

}
