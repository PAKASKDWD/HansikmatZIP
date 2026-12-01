
// ▣ CSRF AJAX 사용시 설정 및 실행하기 
// templates/layout/layout_main.html 파일의 meta 태그 안에있는 content를 가져와서 AJAX  beforeSend(데이터를 전송하기전) 에 HTTP Header 를 SET 해야 한다.
const token = $("meta[name='_csrf']").attr("content");
const header = $("meta[name='_csrf_header']").attr("content");
 
// 선택한 재료를 관리하는 Map
const selected = new Map(); // selected 는 사용자가 선택한 재료들을 저장하기 위한 변수임.

const ICON_BASE = '/hansikmatzip/imges/jungyj/ingredients/';  // 아이콘 폴더

// icon 값(예: 'beef')으로 <img>를 만들어 반환. 파일이 없으면 이미지를 숨겨서 재료명 글자만 보이게 함
function createIcon(icon) {
    const $img = $('<img class="ingredient-img" alt="" loading="lazy">')
                 .attr('src', ICON_BASE + icon + '.svg');
    $img.on('error', function () { $(this).hide(); });  // 이미지 오류 이벤트는 위임이 안 되므로 직접 바인딩
    return $img;
}


// [수정] 2차원 배열 → 객체 배열
// name: 대표명(화면 표시 + 서버 전송), aliases: 동의어(검색/이모지 찾기용), icon: 지금은 이모지, 나중에 SVG 파일명으로 교체
const ingredients = [
    { name:'소고기',   aliases:[],            icon:'🥩' },
    { name:'돼지고기', aliases:[],            icon:'🍖' },
    { name:'닭고기',   aliases:['치킨'],      icon:'🍗' },
    { name:'베이컨',   aliases:[],            icon:'🥓' },
    { name:'소시지',   aliases:['소세지'],    icon:'🌭' },
    { name:'생선',     aliases:[],            icon:'🐟' },
    { name:'고등어',   aliases:[],            icon:'🐟' },
    { name:'멸치',     aliases:[],            icon:'🐟' },
    { name:'새우',     aliases:[],            icon:'🦐' },
    { name:'게',       aliases:['꽃게'],      icon:'🦀' },
    { name:'오징어',   aliases:[],            icon:'🦑' },
    { name:'굴',       aliases:[],            icon:'🦪' },   // 임시 (기존 🧈은 버터와 중복)
    { name:'문어',     aliases:[],            icon:'🐙' },
    { name:'바닷가재', aliases:['랍스터'],    icon:'🦞' },
    { name:'다시마',   aliases:[],            icon:'🌿' },
    { name:'달걀',     aliases:['계란'],      icon:'🥚' },
    { name:'우유',     aliases:[],            icon:'🥛' },
    { name:'치즈',     aliases:[],            icon:'🧀' },
    { name:'버터',     aliases:[],            icon:'🧈' },
    { name:'두부',     aliases:[],            icon:'🧊' },   // 임시 (기존 ⬜)
    { name:'콩',       aliases:[],            icon:'🫘' },
    { name:'콩나물',   aliases:[],            icon:'🌱' },
    { name:'양파',     aliases:[],            icon:'🧅' },
    { name:'마늘',     aliases:[],            icon:'🧄' },
    { name:'대파',     aliases:['쪽파'],      icon:'🌿' },
    { name:'고추',     aliases:[],            icon:'🌶️' },
    { name:'당근',     aliases:[],            icon:'🥕' },
    { name:'가지',     aliases:[],            icon:'🍆' },
    { name:'호박',     aliases:[],            icon:'🎃' },
    { name:'오이',     aliases:[],            icon:'🥒' },
    { name:'토마토',   aliases:[],            icon:'🍅' },
    { name:'배추',     aliases:[],            icon:'🥬' },
    { name:'무',       aliases:[],            icon:'🫚' },   // 임시 (기존 🥕은 당근과 중복)
    { name:'청경채',   aliases:[],            icon:'🥬' },
    { name:'양배추',   aliases:[],            icon:'🥬' },
    { name:'시금치',   aliases:[],            icon:'🥬' },
    { name:'상추',     aliases:[],            icon:'🥬' },
    { name:'김치',     aliases:[],            icon:'🥢' },
    { name:'버섯',     aliases:[],            icon:'🍄' },
    { name:'표고버섯', aliases:[],            icon:'🍄' },
    { name:'브로콜리', aliases:[],            icon:'🥦' },
    { name:'아보카도', aliases:[],            icon:'🥑' },
    { name:'피망',     aliases:['파프리카'],  icon:'🫑' },
    { name:'감자',     aliases:[],            icon:'🥔' },
    { name:'고구마',   aliases:[],            icon:'🍠' },
    { name:'옥수수',   aliases:[],            icon:'🌽' },
    { name:'곡물',     aliases:[],            icon:'🌾' },
    { name:'쌀',       aliases:['밥'],        icon:'🍚' },
    { name:'빵',       aliases:[],            icon:'🍞' },
    { name:'국수',     aliases:['면'],        icon:'🍜' },
    { name:'파스타',   aliases:[],            icon:'🍝' },
    { name:'사과',     aliases:[],            icon:'🍎' },
    { name:'배',       aliases:[],            icon:'🍐' },
    { name:'수박',     aliases:[],            icon:'🍉' },
    { name:'딸기',     aliases:[],            icon:'🍓' },
    { name:'포도',     aliases:[],            icon:'🍇' },
    { name:'귤',       aliases:['감귤'],      icon:'🍊' },
    { name:'레몬',     aliases:[],            icon:'🍋' },
    { name:'복숭아',   aliases:[],            icon:'🍑' },
    { name:'파인애플', aliases:[],            icon:'🍍' },
    { name:'블루베리', aliases:[],            icon:'🫐' },
    { name:'키위',     aliases:[],            icon:'🥝' },
    { name:'소금',     aliases:[],            icon:'🧂' },
    { name:'간장',     aliases:[],            icon:'🫙' },
    { name:'된장',     aliases:[],            icon:'🥣' },
    { name:'고추장',   aliases:[],            icon:'🥣' },
    { name:'설탕',     aliases:[],            icon:'🧂' },
    { name:'참기름',   aliases:[],            icon:'🫙' },
    { name:'들기름',   aliases:[],            icon:'🫙' },
    { name:'식용유',   aliases:['기름'],      icon:'🫙' },
    { name:'올리브유', aliases:['올리브오일'], icon:'🫒' }
];
   

// [추가] guessEmoji() 전용: 대표명과 동의어를 모두 펼친 뒤 "긴 단어 먼저" 정렬한 목록
// 이렇게 하면 '고추장'이 '고추'보다, '콩나물'이 '콩'보다 먼저 비교됨
// 반드시 ingredients 배열 "아래"에 둬야 함 (위에 두면 ingredients가 아직 없어서 오류)
const iconLookup = [];
ingredients.forEach(function (item) {
    [item.name].concat(item.aliases).forEach(function (word) {
        iconLookup.push({ word: word, icon: item.icon });
    });
});
iconLookup.sort(function (a, b) { return b.word.length - a.word.length; });
	 
 // 이 두 개중에 하나만 선택해야 함 아마 질문 기반으로 할 것이니 밑에 것을 써야할 것임
// 레시피 추천 요청 URL 및 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
   const API = {
       recommend: '/hansikmatzip/recipes/recommend',  // 레시피 추천 요청 URL
       detail: function (id) { 
       	return '/hansikmatzip/recipes/' + encodeURIComponent(id); 
       }   // 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
   };
  
/*    
   // 레시피 검색 URL 및 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
   const API = {
       search: '/hansikmatzip/recipes/search', // 레시피 검색 URL
       detail: function (id) {
           return '/hansikmatzip/recipes/' + encodeURIComponent(id);
       } // 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
   };
*/
   
   
/*
   encodeURIComponent()는 JavaScript에서 제공하는 URL 인코딩 함수입니다.
   정확히는 URL의 일부에 사용할 문자열을 안전하게 변환하는 함수입니다.
   여기서는 레시피 ID에 특수문자나 한글 등이 포함되어 있더라도 URL 경로에 안전하게 사용할 수 있도록 변환하는 역할을 합니다.
   
   이 함수는 문자열에서 URL에 특별한 의미를 가질 수 있는 문자를 %로 시작하는 인코딩 문자열로 변환합니다.
   예를 들어 다음과 같습니다.
console.log(encodeURIComponent("소고기"));
 // %EC%86%8C%EA%B3%A0%EA%B8%B0

console.log(encodeURIComponent("A B"));
 // A%20B

console.log(encodeURIComponent("A&B"));
 // A%26B

console.log(encodeURIComponent("A/B"));
 // A%2FB

특히 공백은 %20, &는 %26, /는 %2F로 변환됩니다.
특히 /, ?, #, &처럼 URL 구조에 특별한 의미가 있는 문자는 URL 경로에 그대로 사용하면 안되므로 반드시 인코딩하는 것이 중요합니다.
	
예를 들어 레시피 ID가 "A&B"라고 가정하겠습니다.		
const id = "A&B";

// 인코딩하지 않은 경우
const url1 = '/recipes/' + id;

// 인코딩한 경우
const url2 = '/recipes/' + encodeURIComponent(id);

console.log(url1); // /recipes/A&B
console.log(url2); // /recipes/A%26B		


API 객체에는 두 가지 속성이 있습니다.
-----------------------------------------------------
속성			의미
-----------------------------------------------------
recommend	레시피 추천 요청 URL
detail		레시피 ID를 전달받아 상세 조회 URL을 생성하는 함수

예를 들어 다음과 같이 사용합니다.

console.log(API.recommend);
// /recipes/recommend

console.log(API.detail("123"));
// /recipes/123

console.log(API.detail("소고기"));
// /recipes/%EC%86%8C%EA%B3%A0%EA%B8%B0

console.log(API.detail("A&B"));
// /recipes/A%26B
*/

$(function () {
	
	// 문서가 로딩되어지면 재료 목록을 반복하면서, 각 재료에 해당하는 '재료명' 과 '이모지' 를 <button> 요소로 동적으로 생성하고 HTML 화면에 출력해주기 
    // 아이콘 생성: jQuery 객체 생성, 속성 지정, 자식 추가
    $.each(ingredients, function (_, item) {
    	                // 인덱스가 필요 없으므로 index 대신 _를 사용한 것입니다. _는 특별한 예약어가 아니라 일반적인 매개변수 이름입니다.
    	
		const $button = $('<button type="button" class="ingredient-btn"></button>')
		// [수정] item[0] → item.name, item[1] → item.icon
		.attr('data-ingredient-name', item.name)
		.attr('data-ingredient-emoji', item.icon)
		// [추가] 검색창에서 동의어로도 찾을 수 있도록 동의어를 속성에 저장
		.attr('data-ingredient-alias', item.aliases.join(' '))
		.attr('aria-pressed', 'false');
    	                
    	// const $button = $('<button type="button" class="ingredient-btn"></button>'); 은 jQuery를 이용하여 새로운 HTML 버튼 요소를 생성하는 것이다. 
    	// class="ingredient-btn" 은 static/dist/css/recipe-recommend.css 파일에서 지정한 CSS 클래스임.
        
    	// jQuery의 .attr()은 HTML 요소의 속성을 설정하거나 가져오는 메서드입니다.
        // $(선택자).attr('속성이름', '속성값');
    	// item[0] 은 '재료명'임   소고기  돼지고기  닭고기  베이컨  소시지
        // item[1] 은 '이모지'임    🥩     🍖     🍗    🥓     🌭
        
        /*
			<button type="button"
			        class="ingredient-btn"
			        data-ingredient-name="소고기"
			        data-ingredient-emoji="🥩"
			        aria-pressed="false">
			</button>
			
			각 속성의 의미는 다음과 같습니다.
			-----------------------------------------------------------------
			속성						설명
			-----------------------------------------------------------------
			type="button"			클릭해도 폼을 자동 제출하지 않는 일반 버튼
			class="ingredient-btn"	CSS 스타일이나 jQuery 선택에 사용할 클래스
			data-ingredient-name	재료명을 저장하는 사용자 정의 데이터 속성
			data-ingredient-emoji	재료 이모지를 저장하는 사용자 정의 데이터 속성
			aria-pressed="false"	현재 버튼이 선택되지 않은 상태임을 보조기술에 알림

			특히 data-* 속성은 HTML에서 사용자 정의 데이터를 저장하기 위해 사용합니다.
			
			나중에 다음과 같이 값을 가져올 수 있습니다.
			const name = $button.attr('data-ingredient-name');
			const emoji = $button.attr('data-ingredient-emoji');

			console.log(name);  // 소고기
			console.log(emoji); // 🥩
        */
        
                
	     $('<span class="ingredient-emoji"></span>').text(item.icon).appendTo($button);
			// 1단계 <span> 요소 생성 ==> <span class="ingredient-emoji"></span>
			//                         class="ingredient-emoji" 은 static/dist/css/recipe-recommend.css 파일에서 지정한 CSS 클래스임.
			// 2단계 생성된 <span> 요소에 .text(item[1]) 을 실행함 item[1] 은 '이모지'임 🥩
			//      <span class="ingredient-emoji">🥩</span> 이 되어짐
			// 3단계 <span class="ingredient-emoji">🥩</span>.appendTo($button)
			//      생성한 <span> 요소를 $button 요소의 마지막 자식으로 추가합니다.
			// 결과적으로 
			/*
				<button type="button" 
				        class="ingredient-btn"
				        data-ingredient-name="소고기"
				        data-ingredient-emoji="🥩"
				        aria-pressed="false">
				    <span class="ingredient-emoji">🥩</span>
				</button>
				이 되어짐. 	
			*/
	        
		  $('<span class="ingredient-name"></span>').text(item.name).appendTo($button);
			// 결과적으로 
			/*
				<button type="button" 
			            class="ingredient-btn"
			            data-ingredient-name="소고기"
			            data-ingredient-emoji="🥩"
			            aria-pressed="false">
			        <span class="ingredient-emoji">🥩</span>
			        <span class="ingredient-name">소고기</span>
			    </button>
			    이 되어짐. 
			*/	
				
	      $('div[id="ingredientGrid"]').append($button); 
		  // <div id="ingredientGrid"> 의 마지막 자식으로 $button 요소를 추가한다.  
    });
	
	filterIngredients();
    
    
    // jQuery 이벤트 등록 및 동적 요소 이벤트 위임     
    // 직접 이벤트 등록하는 방식
 /*   
    $('div[id="ingredientGrid"] > button[data-ingredient-name]').on('click', function () {
        toggleIngredient($(this).attr('data-ingredient-name'), $(this).attr('data-ingredient-emoji'));
    });
 */   
    // 또는
    // 이벤트 위임하는 방식
    /*
      이벤트 위임(Event Delegation) 이란 자식 요소에 이벤트를 직접 등록하지 않고, 
      부모 요소에 이벤트를 등록하여 자식 요소에서 발생한 이벤트를 처리하는 방식입니다.
      jQuery에서는 주로 .on() 메서드의 두 번째 파라미터에 자식 요소 선택자를 지정하여 구현합니다.
      $(부모요소).on(이벤트종류, 자식요소선택자, 이벤트처리함수);
    */
    $('div[id="ingredientGrid"]').on('click', '[data-ingredient-name]', function () {
        toggleIngredient($(this).attr('data-ingredient-name'), $(this).attr('data-ingredient-emoji'));
    });
    /* $(부모요소).on(이벤트종류, 자식요소선택자, 이벤트처리함수);
       자식요소선택자인 [data-ingredient-name]의 의미 : 대괄호 []를 이용한 선택자는 속성 선택자(Attribute Selector) 입니다.
       이것은 data-ingredient-name이라는 속성을 가지고 있는 모든 HTML 요소를 선택한다는 의미입니다.
       $(this)는 부모요소인 $('div[id="ingredientGrid"]')가 아니라, 자식요소선택자인 [data-ingredient-name] 속성을 가진 자식 요소 중 이벤트가 처리되는 요소를 가리킵니다. 
    */
    
    // 이벤트 위임하는 방식
    $('div[id="selectedList"]').on('click', '[data-remove]', function () {
        selected.delete($(this).attr('data-remove')); // JavaScript Map 인 selected 에서 데이터 삭제 하기
        renderSelected(); 
        // 사용자가 선택한 재료 목록을 화면에 표시하고, 재료 개수와 버튼의 선택 상태를 갱신하는 함수 호출
    });
     
       
    // 재료 검색창에 글자를 입력하거나 삭제할 때마다 filterIngredients() 함수 실행하기.   
    $('input[id="ingredientSearch"]').on('input', filterIngredients);
    /*
       jQuery에서 'input' 이벤트는 사용자가 <input>, <textarea> 등의 입력 요소에 값을 입력하거나 수정할 때 발생하는 이벤트입니다.
       
       keyup은 키보드의 키를 놓았을 때 발생하는 이벤트입니다.
       예를 들어 마우스로 텍스트를 붙여넣거나 삭제하면 keyup 이벤트가 발생하지 않을 수 있습니다.

       반면 input 이벤트는 키보드뿐 아니라 붙여넣기, 잘라내기 등 사용자의 다양한 입력 변경을 감지할 수 있습니다.
       따라서 검색창에서는 keyup보다 input 이벤트를 사용하는 것이 일반적으로 더 적절합니다.
    */
    
    // 추가 버튼 클릭시 addCustomIngredient 함수 실행하기 
    $('button[id="addCustomBtn"]').on('click', addCustomIngredient);
    
    // 목록에 없는 재료 입력란에 값을 넣고 엔터하는 경우 addCustomIngredient 함수 실행하기    
 /*      
    $('input[id="customIngredient"]').on('keyup', function (e) {
        if (e.keyCode == 13) { e.preventDefault(); addCustomIngredient(); }
        //  keyCode는 현재 사용이 권장되지 않는(deprecated) 속성입니다.
        
        //  e.preventDefault(); 
        //  이벤트에 대한 브라우저의 기본 동작을 취소합니다.
        //  예를 들어 입력창이 <form> 내부에 있을 때 Enter 키를 누르면 폼이 제출될 수 있습니다.
        //  keydown에서 preventDefault()를 실행하면 Enter 키의 기본 동작을 미리 차단할 수 있습니다.
        //  반면 keyup은 키를 놓을 때 발생하므로, 이미 keydown 단계에서 폼 제출이 시작되었을 수 있습니다.
        //  따라서 keyup에서 preventDefault()를 호출해도 앞서 발생한 폼 제출을 막지 못할 수 있습니다.
    });
 */
    // 또는   
    // 목록에 없는 재료 입력란에 값을 넣고 엔터하는 경우 addCustomIngredient 함수 실행하기    
    $('input[id="ingredientSearch"]').on('keydown', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); addCustomIngredient(); }
        //  e.key === 'enter' 하면 오류발생. 대,소문자를 구분하므로 반드시 'Enter' 로 해야 함.
        // keydown에서 preventDefault()를 실행하면 Enter 키의 기본 동작을 미리 차단할 수 있습니다.
    });
    
    
    // "전체 삭제" 버튼 클릭
    $('button[id="clearAllBtn"]').on('click', function () { 
    	selected.clear();  // 자바스크립트 Map 에 저장된 모든 데이터 전체 삭제 
    	renderSelected();  // 사용자가 선택한 재료 목록을 화면에 표시하고, 재료 개수와 버튼의 선택 상태를 갱신하는 함수 호출 
    });
    
    
    /*
        <button type="submit" id="recommendBtn" class="btn btn-brand w-100 py-2">
				🔎 이 재료로 레시피 추천받기
		</button>
		을 클릭하면 처리해주는 이벤트 핸들러임.		
    */
    
    
	$('button[id="backBtn"]').on('click', function () {
	    history.back();
	});


	$('form[id="recipeSearchForm"]').on('submit', function (event) {
	    event.preventDefault();
		// [수정] searchRecipes() → recommendRecipes() (재료+질문을 함께 보내는 통합 함수)
		recommendRecipes();
	});


	// 추천레시피 결과물에서 "조리 방법 보기" 버튼을 클릭시 이벤트 처리 하기
	// 검색 결과는 동적으로 생성되므로 이벤트 위임 사용
	$('div[id="recipeResults"]').on('click', '#retryRecommendBtn', recommendRecipes);

	$('div[id="recipeResults"]').on('click', '#retryRecommendBtn', searchRecipes);
	// 이것은 오류 화면 출력 함수에서 나오는 것이라서 별 소용이 없을 듯 함.
	// recommendRecipes 함수는 사용자가 선택한 재료를 서버로 전송하여 AI 추천 레시피를 받아오고, 그 결과를 화면에 출력하는 함수입니다.

	// [추가] 예시 질문 버튼(15분 요리 등) 클릭 시 질문 입력창에 채우고 포커스 이동
	// 버튼이 HTML에 고정되어 있어 이벤트 위임은 필요 없지만, 목록이 바뀔 수 있으니 부모(#quickQuestionList)에 위임
	$('div[id="quickQuestionList"]').on('click', 'button[data-question]', function () {
	    $('input[id="recipeSearchInput"]').val($(this).attr('data-question')).trigger('focus');
	});
	
});// end of $(function () {})=============================================================


   //normalize() 함수는 전달받은 값(value)을 문자열(String)로 변환한 다음, 문자열에 포함된 모든 공백 문자를 제거하여 반환하는 함수입니다.
   function normalize(value) {
       return String(value ?? '').replace(/\s/g, '');
   }
/*
  여기서 ??는 JavaScript의 Null 병합 연산자(Nullish Coalescing Operator) 입니다.
   
  value ?? ''
  이 코드는 다음과 같은 의미입니다.
  - value가 null이면 ''을 사용합니다.
  - value가 undefined이면 ''을 사용합니다.
  - 그 외에는 value를 그대로 사용합니다.
				   
     console.log(null ?? '');       // ''
     console.log(undefined ?? '');  // ''
     console.log('소고기' ?? '');    // '소고기'
     console.log(100 ?? '');       // 100
     console.log(0 ?? '');         // 0
				   
  특히 ??와 ||는 차이가 있습니다.
  console.log(0 ?? '기본값'); // 0
  console.log(0 || '기본값'); // 기본값
  ??는 null, undefined일 때만 오른쪽 값을 사용하지만, ||는 null, undefined 뿐만 아니라 0, false, '' 처럼 falsy인 값에도 오른쪽 값을 사용합니다.
						   
  String(value ?? '')의 의미
  
  String()은 전달받은 값을 문자열로 변환하는 JavaScript 내장 함수입니다.
  console.log(String(100));       // "100"
  console.log(String(true));      // "true"
  console.log(String('소고기'));   // "소고기"
						   
  그래서 String(value ?? '') 은
  value가 null 또는 undefined이면 빈 문자열로 변환하고, 그 외에는 전달받은 값을 문자열로 변환합니다.
  String(null ?? '')       // ""
  String(undefined ?? '')  // ""
  String(100 ?? '')        // "100"
  String('소고기' ?? '')    // "소고기"
	
  
  .replace(/\s/g, '')의 의미
  ---------------------------------------------------
  코드       의미
  ---------------------------------------------------
  / ... /	정규표현식(Regular Expression)을 나타냄
  \s		공백 문자(스페이스, 탭, 줄바꿈 등)를 찾음
  g			global의 약자로 문자열 전체에서 찾음
  ''		찾은 문자를 빈 문자열로 변경

  즉, .replace(/\s/g, '') 는 정규표현식을 사용하여 문자열 전체에서 모든 공백 문자를 찾아서 공백을 제거하는 것 입니다.
*/
   

// 서버에서 받은 문자열을 HTML에 안전하게 표시하기 위해 변환해주는 함수
   function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')   // & → &amp;
        .replace(/</g, '&lt;')    // < → &lt;
        .replace(/>/g, '&gt;')    // > → &gt;
        .replace(/"/g, '&quot;')  // " → &quot;
        .replace(/'/g, '&#39;');  // ' → &#39;
}
// escapeHtml()은 서버에서 받은 레시피명이나 사용자가 입력한 재료명 등을 HTML 문자열에 삽입할 때, 해당 데이터가 HTML 태그로 실행되지 않고 일반 텍스트로 표시되도록 하기 위한 함수입니다.   
/*
	다음은 escapeHtml() 함수를 실행했을 때의 예시입니다.
	입력 문자열	변환 결과
	소고기	소고기
	<b>소고기</b>	&lt;b&gt;소고기&lt;/b&gt;
	A & B	A &amp; B
	"소고기"	&quot;소고기&quot;
	'감자'	&#39;감자&#39;
	
	브라우저가 문자열을 실제 <img> 태그로 해석하면서 의도하지 않은 JavaScript가 실행될 수 있습니다.
	이러한 보안 취약점을 XSS(Cross-Site Scripting, 교차 사이트 스크립팅) 라고 합니다.
	XSS(Cross-Site Scripting, 교차 사이트 스크립팅) 공격을 막기 위한 것입니다.
*/
   
	
// guessEmoji() 함수는 재료 이름(name)에 해당하는 이모지를 찾아 반환하는 함수입니다.
function guessEmoji(name) {
    let result = '🥗';  // 기본 이모지. 이모지는 이미지가 아니라 문자열 타입이다.

    name = String(name ?? ''); // name 이 null 또는 undefined 이라면 '' 을 사용하고, 
                               // name 이 null 도 아니고 undefined 이 아니라면 name 을 사용한다. 
                               // 이것을 문자열로 변환시켜서 name 에 대입한다. 

    $.each(iconLookup, function (_, item) {
        if (name.includes(item.word)) {
            result = item.icon;
            return false;  // break; 와 같은 기능이다.
        }
    });

    return result;
}



// filterIngredients() 함수는 사용자가 재료 검색창에 입력한 검색어를 기준으로, 검색어가 포함된 재료 버튼만 화면에 표시하고 일치하는 재료의 개수를 보여주는 함수이다. 
   function filterIngredients() {
       const keyword = normalize($('input[id="ingredientSearch"]').val());  // 재료 검색어
       let count = 0;  
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {
           const $button = $(this);
		   const target = normalize($button.attr('data-ingredient-name') + ' ' + $button.attr('data-ingredient-alias'));
		   const visible = target.includes(keyword);
           // 버튼 속성 'data-ingredient-name' 의 값에 검색어가 들어가 있으면 visible 은 true, 들어가 있지 않으면 visible 은 false 를 가지도록 한다. 
           
           $button.prop('hidden', !visible); // 재료명이 검색어와 일치하는지에 따라 버튼을 화면에 표시하거나 숨기는 기능
                                             // 검색어가 들어가 있는 버튼은 숨기지 말고, 검색어가 들어가 있지 않는 버튼은 숨긴다. 
                                             
           if (visible) count++; // 재료명 검색어를 가지고 있는 버튼 개수만큼 count 증가시키기
       }); 
       $('span[id="ingredientResultCount"]').text(count + '개');
   }
   

   /*
      renderSelected() 함수는 사용자가 선택한 재료 목록을 화면에 표시하고, 재료 개수와 버튼의 선택 상태를 갱신하는 함수입니다.
      toggleIngredient() 함수가 selected라는 Map에 재료를 추가하거나 삭제하는 역할이라면, 
      renderSelected() 함수는 변경된 Map의 내용을 HTML 화면에 반영하는 역할을 합니다. 
   */
   function renderSelected() {
       const values = Array.from(selected.values());   // selected Map 에 저장된 재료들을 배열로 변환합니다.
    // 또는    
    // const values = [...selected.values()];  // selected Map 에 저장된 재료들을 배열로 변환합니다.
    /*
       values에는 다음과 같은 배열이 저장됩니다.  
    [
      { key: '소고기',  name: '소고기',   emoji: '🥩' },
      { key: '돼지고기', name: '돼지고기', emoji: '🍖' },
      { key: '닭고기',  name: '닭고기',   emoji: '🍗' }
    ]
    */
       
       $('span[id="selectedCount"]').text(values.length);  // 선택된 재료 개수를 화면에 표시합니다.
       const $list = $('div[id="selectedList"]').empty();  // <span class="text-secondary small py-2" id="selectedEmpty">아래에서 재료를 선택해 주세요.</span> 를 비움.
       
       if (values.length === 0) {
           $('<span class="text-secondary small py-2" id="selectedEmpty"></span>')
               .text('선택한 재료가 여기에 표시돼요.').appendTo($list);
       }
       
       $.each(values, function (_, item) {
       	// item 은 { key: '소고기',  name: '소고기',   emoji: '🥩' } 와 같이 되어짐.
           
       	const $chip = $('<span class="selected-chip"></span>'); // class="selected-chip" 은 static/dist/css/recipe-recommend.css 파일에서 지정한 CSS 클래스임.
           $('<span class="emoji"></span>').text(item.emoji).appendTo($chip); // 이모지 스팬태그를 $chip 속에 마지막 자식 태그로 넣어줌.
           $('<span></span>').text(item.name).appendTo($chip); // 재료명이 들어간 스팬태그를 만들어서 $chip 속에 마지막 자식 태그로 넣어줌.
           
           // 삭제 버튼 생성
           $('<button type="button" class="remove-chip">×</button>')
               .attr('data-remove', item.key)
               .attr('aria-label', item.name + ' 삭제').appendTo($chip); // × 버튼태그를 만들어서 $chip 속에 마지막 자식 태그로 넣어줌.
           /*
             소고기라면 다음 HTML이 만들어집니다.
             <button type="button"
                     class="remove-chip"
                     data-remove="소고기"
                     aria-label="소고기 삭제">×</button>
                     
             여기서 data-remove는 삭제할 재료의 키를 저장합니다.
             aria-label은 스크린 리더 등 보조기술에서 버튼의 목적을 알 수 있도록 설명을 제공합니다.

             단, 이 코드는 삭제 버튼을 생성할 뿐 실제 삭제 기능을 수행하지는 않습니다. 삭제하려면 별도의 클릭 이벤트 처리 코드가 필요합니다.        
           */
           
           $list.append($chip); // 지금까지 생성한 이모지, 재료명, 삭제 버튼을 포함하는 $chip을 'div[id="selectedList"]' 속에 마지막 자식 태그로 넣어줌.
           /*
               결과적으로 다음과 같은 HTML이 만들어집니다.
			<div id="selectedList">
			    <span class="selected-chip">
			        <span class="emoji">🥩</span>
			        <span>소고기</span>
			        <button type="button"
			                class="remove-chip"
			                data-remove="소고기"
			                aria-label="소고기 삭제">×</button>
			    </span>
			</div>
           */
       });// end of $.each(values, function (_, item) {})----------------------
       
       
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {	
           const $button = $(this);
           const active = selected.has(normalize($button.attr('data-ingredient-name')));
        /*   
           const active = true;  // 선택된 재료
           const active = false; // 선택되지 않은 재료
        */   

           $button.toggleClass('selected', active).attr('aria-pressed', String(active));
        /*
           $button.toggleClass('selected', active);
        
           jQuery의 toggleClass()는 CSS 클래스를 추가하거나 제거하는 메서드입니다.
        	두 번째 파라미터에 Boolean 값을 전달하면 다음과 같이 동작합니다.
        -------------------------------------
        	 active		동작
        	-------------------------------------
         true		selected 클래스 추가
         false		selected 클래스 제거

        	예를 들어 active가 true이면 다음과 같이 변경됩니다.
        <button class="ingredient-btn selected">
            소고기
        </button>
            
        반대로 active가 false이면 selected 클래스가 제거됩니다.
	    <button class="ingredient-btn">
	        소고기
	    </button>
	    
	    그러므로 CSS에서 .ingredient-btn.selected에 선택 상태 스타일이 정의되어 있다면, 이 클래스에 따라 버튼의 배경색이나 테두리 등이 변경됩니다.    
	        
	    static/dist/css/recipe-recommend.css 파일에서 아래와 같이 정의 되어 있음. 
	    .ingredient-btn.selected { background:var(--brand-soft); border-color:var(--brand); box-shadow:inset 0 0 0 1px var(--brand); }
	    ==> .ingredient-btn.selected 은 ingredient-btn 클래스와 selected 클래스를 모두 가지고 있는 HTML 요소를 선택합니다.
	    ==> 중요한 점: 클래스 사이에 공백이 없습니다.
	    
	    static/dist/css/recipe-recommend.css 파일에서 아래와 같이 정의 되어 있음. 
	    .ingredient-btn.selected::after { content:"✓"; position:absolute; top:5px; right:7px; display:grid; place-items:center; width:18px; height:18px; border-radius:50%; background:var(--brand); color:#fff; font-size:.7rem; font-weight:800; }
	    ==> .ingredient-btn.selected::after의 의미 
	       1.ingredient-btn 클래스와 selected 클래스를 모두 가지고 있는 HTML 요소를 선택합니다.
	       2.::after는 해당 요소의 마지막 자식처럼 표시되는 가상 요소(Pseudo-element) 를 의미합니다.
	       HTML에 실제로 별도의 <span> 등을 작성하지 않아도, CSS를 통해 요소의 내용 뒤에 텍스트나 장식 등을 표시할 수 있습니다.
	       
	       예를 들어 다음 HTML이 있다고 가정하겠습니다.
	       <button class="ingredient-btn selected">소고기</button>
	       
	       CSS를 다음과 같이 작성하면
	       .ingredient-btn.selected::after {
	    	    content: "✓";
	    	    margin-left: 8px;
	    	    color: green;
	    	}
	       
	       화면에는 다음과 같이 표시됩니다.
	       
	       소고기 ✓
	       선택된 버튼의 텍스트 뒤에 체크 표시가 추가된 예시
	       
	       즉, ::after를 이용하여 선택된 재료 버튼에 체크 표시를 추가할 수 있습니다.
	       이때 체크 표시는 실제 HTML 자식 요소가 아니라 CSS가 생성한 가상 요소입니다.
	       
	       CSS에는 ::after 외에도 ::before가 있습니다.
	       // 요소의 내용 앞에 표시 
	       .ingredient-btn.selected::before {
	           content: "✓ ";
	       }

	       // 요소의 내용 뒤에 표시 
	       .ingredient-btn.selected::after {
	           content: " ✓";
	       }
	       ------------------------------------------
	        선택자		의미					표시 예시
	       ------------------------------------------
	        ::before	요소 내용 앞에 생성		✓ 소고기
	        ::after		요소 내용 뒤에 생성		소고기 ✓
	       ------------------------------------------

	       ::before, ::after는 보통 content 속성과 함께 사용하며, 아이콘이나 장식 요소를 추가할 때 자주 사용합니다.
	       
	       
	       
	       $button.toggleClass('selected', active).attr('aria-pressed', String(active));
	       'aria-pressed'는 토글 버튼의 눌림 상태를 보조기술에 알리는 ARIA 속성입니다.
	       
	       ARIA(Accessible Rich Internet Applications) 속성은 웹 접근성(Web Accessibility)을 높이기 위해 HTML 요소에 추가하는 속성으로서,
	       웹 콘텐츠를 장애인(시각장애인, 지체장애인)도 쉽게 사용할 수 있도록 지원하기 위한 기술이다.
	       특히 스크린 리더(Screen Reader)와 같은 보조기술이 HTML 요소의 역할이나 상태를 정확하게 이해하도록 도와줍니다.
	       모든 HTML 요소에 ARIA 속성을 반드시 사용해야 하는 것은 아닙니다. 다만 현재 레시피 프로젝트의 재료 선택 버튼처럼 선택 상태가 바뀌는 토글 버튼에는 aria-pressed를 사용하는 것이 좋습니다.  
	       ARIA(Accessible Rich Internet Applications) 속성은 없어도 동작하는데 전혀 문제가 되지 않습니다.
	       
	       <button type="button">소고기</button>
	       일반 사용자는 버튼을 보고 클릭할 수 있습니다.
	       스크린 리더도 HTML의 <button> 태그를 통해 버튼이라는 사실을 알 수 있습니다.
	       하지만 이 버튼이 현재 선택된 상태인지, 선택되지 않은 상태인지는 알기 어렵습니다.
	       이때 다음과 같이 작성할 수 있습니다.
		   <button type="button" aria-pressed="true">
		       소고기
		   </button>
		   이제 스크린 리더는 버튼의 눌림 상태도 사용자에게 전달할 수 있습니다.
		   
		   aria-pressed 속성은 버튼이 토글 버튼으로 동작할 때 눌림 상태를 나타냅니다.
		   ---------------------------------------------
		    속성값					의미
		   ---------------------------------------------
		    aria-pressed="true"		버튼이 눌린 상태, 즉 선택된 상태
		    aria-pressed="false"	버튼이 눌리지 않은 상태
		    aria-pressed="mixed"	혼합 상태
		    속성 없음					눌림 상태를 정의하지 않은 일반 버튼
        */            
       });// end of $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {})-------------
       
       
   }// end of function renderSelected()-------------------------------------------------------

   
   // toggleIngredient() 함수는 사용자가 재료 버튼을 클릭했을 때, 해당 재료가 선택되어 있으면 선택을 해제하고, 선택되어 있지 않으면 새롭게 선택하는 함수입니다.
   // 즉, selected라는 Map에 재료를 추가하거나 Map에 재료를 삭제하는 역할을 하는 함수입니다.
   function toggleIngredient(name, emoji) {
       const key = normalize(name); // 위에서 생성한 normalize() 함수는 전달받은 값(value)을 문자열(String)로 변환한 다음, 문자열에 포함된 모든 공백 문자를 제거하여 반환하는 함수입니다.
       /*
		normalize('소고기');       // '소고기'
		normalize('소 고 기');     // '소고기'
		normalize('  소고기  ');   // '소고기'
		normalize('돼지 고기');    // '돼지고기'
       */
       // 이렇게 정규화된 문자열을 Map의 키로 사용하면 공백 차이 때문에 같은 재료가 중복 저장되는 것을 방지할 수 있습니다.
       
       
       // selected는 맨 위에서 설정한 사용자가 선택한 재료들을 저장하는 Map 객체입니다.
       /*
          Map의 has() 메서드는 지정한 키가 Map에 존재하는지 검사합니다.
          - 존재하면 true
          - 존재하지 않으면 false
       */
       if (selected.has(key)) {  // selected.has(key) 은 JavaScript Map 에서 키 존재 여부 확인하는 것임. Java 인 경우는 selected.containsKey(key) 에 해당함. 	
       	selected.delete(key); // selected.delete(key) 은 JavaScript Map 에서 데이터를 데이터 삭제하는 것임. Java 인 경우는 selected.remove(key) 에 해당함. 	
       }
       else {
       	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: emoji || guessEmoji(name) 
       		              });
        // selected.set(key, value) 은 JavaScript Map 에서 데이터를 저장하는 것임. Java 인 경우는 selected.put(key, value) 에 해당함. 
        // emoji: emoji || guessEmoji(name) 의 뜻은 전달받은 emoji 값이 참(Truthy)이면 그 값을 사용하고, 거짓(Falsy)이면 guessEmoji(name)을 호출하여 이모지를 구한다는 의미입니다.
        // guessEmoji() 함수는 위에서 생성한 것으로서 재료 이름(name)에 해당하는 이모지를 찾아 반환하는 함수입니다.
       }
       
       renderSelected();
       // renderSelected() 함수는 사용자가 선택한 재료 목록을 화면에 표시하고, 재료 개수와 버튼의 선택 상태를 갱신하는 함수입니다.
       
   }// end of function toggleIngredient(name, emoji)---------------------------
   
   
   // addCustomIngredient() 함수는 사용자가 직접 입력한 재료명을 선택된 재료 목록에 추가하는 함수입니다. 
   // 입력한 재료가 이미 선택되어 있으면 중복 추가하지 않고, 새로운 재료라면 적절한 이모지와 함께 selected Map에 저장합니다.
   function addCustomIngredient() {
       const $input = $('input[id="ingredientSearch"]');  // 재료 입력창 가져오기. id가 customIngredient인 입력 요소를 선택.
       const name = String($input.val()).trim();  // 입력한 재료명 가져오기
       
       if (!name) { // 재료명이 비어 있으면 입력창에 포커스를 이동시키고 함수를 종료합니다.  
        	$input.val('').trigger('focus');
			// trigger는 안의 이벤트 작동시키는 것 여기서는 focus 이벤트 발생시킴
       	return; 
       }
       
       const key = normalize(name); // normalize() 함수를 이용하여 재료명에 포함된 모든 공백을 제거한 후, 
                                    // 이를 재료의 고유 키로 사용합니다.
       
       // 중복 재료 검사 및 추가 
       if (!selected.has(key)) {
        /*
           selected.has(key)를 이용하여 동일한 키의 재료가 이미 존재하는지 확인합니다. 
           존재하지 않으면 재료의 키, 이름, 이모지를 객체로 구성하여 selected Map에 추가합니다. 
           이모지는 guessEmoji() 함수로 결정합니다. 
        */
       	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: guessEmoji(name) });
       }
       
       // 입력창 초기화
       $input.val(''); // 재료 추가 입력창의 내용을 빈 문자열로 초기화합니다.
	    
	   // 이 부분 테스트 확인 필요함
	   // [******추가*****] val('')은 input 이벤트를 발생시키지 않으므로, 필터된 재료 그리드를 전체 보기로 복원
	   filterIngredients();
	   
       // 선택된 재료 목록 갱신
       renderSelected(); 
       
   }// end of function addCustomIngredient()-----------------------------------
   
   
   
   // 이미지 로딩에 실패한 경우 해당 이미지를 화면에서 숨기는 함수
   // 이미지 오류 이벤트는 DOM에서 버블링되지 않으므로 직접 바인딩을 사용
   function hideBrokenImages($container) {
       $container.find('img.recipe-image, img.manual-image').on('error', function () {
           $(this).hide();
       });
   }

   
   // 상세 레시피 조회용 GET 요청
   // 비동기 함수인 fetch() 대신 jQuery $.ajax() 사용
function requestJson(url) {
    return $.ajax({
        url: url,
        method: 'GET',
        dataType: 'json'
    }).catch(function(xhr) {
        throw new Error(xhr.responseJSON?.message || '서버 요청 실패: HTTP ' + xhr.status);
        /*
          ◎ xhr.responseJSON?.message 에서 ?. 은 선택적 체이닝(Optional Chaining)입니다.
            xhr.responseJSON?.message 의 뜻은 xhr.responseJSON 이 null 또는 undefined가 아니라면 xhr.responseJSON.message(서버에서 전달한 JSON 오류 메시지) 를 사용합니다.  
            		
          ◎ || 은 xhr.responseJSON.message(서버에서 전달한 JSON 오류 메시지) 가 없으면 기본 오류 메시지인 '서버 요청 실패: HTTP ' + xhr.status 을 사용합니다.
          
          ◎ throw new Error() : 오류를 발생시켜 호출한 쪽에서 catch로 처리할 수 있도록 합니다.
        */
    });
}
   /*
      [참고]: requestJson() 함수 자체에는 async가 없어도 됩니다. 
             $.ajax()가 비동기 요청을 수행하고 Promise와 호환되는 jQuery Deferred 객체를 반환하기 때문에, 
             호출하는 쪽에서 await requestJson(url)을 사용할 수 있습니다.    
   */
   

   // 검색 결과가 없을 때 출력할 HTML
   function emptyState(title, description) {
       return `<div class="col-12">
                  <div class="empty-state">
                     <div class="empty-icon">🍲</div>
                     <h3 class="h6 fw-bold text-dark">${escapeHtml(title)}</h3>
                     <p class="small mb-0">${escapeHtml(description)}</p>
                  </div>
               </div>`;
   }


   // recommendRecipes() 함수는 사용자가 선택한 재료를 서버로 전송하여 AI 추천 레시피를 받아오고, 그 결과를 화면에 출력하는 함수입니다. 
   function recommendRecipes() {

       // 1. 선택한 재료가 없는 경우
       if (selected.size === 0) {
           alert('재료를 한 개 이상 선택해 주세요.');
           return;
       }

	   // 재료 0 개 인 상태에서 질문 작성하면 안되도록 방지	   
	   if (selected.size === 0) {
	       alert('재료를 한 개 이상 선택해 주세요.');
	       return;
	   }

       
       // 2. 화면 요소
       const $button = $('button[id="recipeSearchButton"]');  //  "레시피 추천받기" 버튼임
       const $results = $('div[id="recipeResults"]'); // "추천 레시피" 결과물이 보여지는 곳
       const $label = $('p[id="resultsLabel"]');  // 재료를 선택하고 추천 버튼을 눌러보세요. 가 들어가 있는 p 태그  
       const $count = $('div.result-count');  // 추천 결과 0개 가 들어가 있는 div 태그

       
       // 3. 서버로 전송할 데이터 생성
       //    이렇게 만든 데이터는 Spring Boot 서버에 레시피 추천을 요청할 때 사용합니다.
	   const requestData = {
	       ingredients: Array.from(selected.values()).map(function (item) {
	           return item.name;
	       }),
	       // [추가] 질문 (비어 있으면 빈 문자열)
	       question: question
	   };
       
       // 위의 것을 화살표 함수를 사용하면 원래 코드를 더 간결하게 작성할 수 있습니다.
/*
       const requestData = {
	    ingredients: Array.from(selected.values()).map(item => item.name)
	};
   */
       
       // 사용자가 선택한 재료 목록(selected Map)에서 재료 이름(item.name)만 추출하여 새로운 배열을 만들고, 
       // 이를 requestData 객체의 ingredients 속성에 저장하는 코드입니다. 
       
       // Array.from()은 반복 가능한 데이터를 JavaScript 배열로 변환하는 메서드입니다.
       // Array.from(selected.values()); // selected Map 에 저장된 재료들을 배열로 변환합니다.
       // 또는 [...selected.values()];    // selected Map 에 저장된 재료들을 배열로 변환합니다.
    /*
       다음과 같은 배열이 되어집니다.  
    [
      { key: '소고기',  name: '소고기',   emoji: '🥩' },
      { key: '돼지고기', name: '돼지고기', emoji: '🍖' },
      { key: '닭고기',  name: '닭고기',   emoji: '🍗' }
    ]
       
       
	.map(function (item) {
	    return item.name;
	})
	
	>>> map()은 배열의 각 요소를 하나씩 가져와서 지정한 함수를 실행하고, 반환된 값들로 새로운 배열을 생성하는 메서드입니다. <<< 
       
	여기서 item은 배열의 각 요소를 의미합니다.
	---------------------------------
	 반복		item.name	반환값
	---------------------------------
	 1번째	'소고기'	    '소고기'
	 2번째	'돼지고기'	    '돼지고기'
	 3번째	'닭고기'	    '닭고기'
	 
	따라서 .map()의 최종 결과는 다음과 같습니다.
	['소고기', '돼지고기', '닭고기']
       
       즉, 각 객체에서 name 속성만 추출한 것입니다.
       
       
       최종 requestData 객체
       const requestData = {
      	    ingredients: ['소고기', '돼지고기', '닭고기']
      	};
       
       이 객체를 서버로 전송할 때는 다음과 같이 JSON 형태의 "문자열" 로 변환합니다.
       JSON.stringify(requestData);
       
       JSON 형태로 표현하면 다음과 같습니다.
       {
           "ingredients": ["소고기", "돼지고기", "닭고기"]
       }
    */
       

       // 4. 추천 버튼 비활성화
       $button.prop('disabled', true).text('추천 중...');
       // $button 은 "🔎 이 재료로 레시피 추천받기" 버튼임

       
       // 5. 로딩 화면 표시
       // $results 은 "추천 레시피" 결과를 담아두는 태그이다. 
       $results.html(`<div class="col-12">
                        <div class="empty-state">
		                <div class="spinner-border text-success" role="status" aria-label="로딩 중"></div>
		                <p class="text-secondary mt-3 mb-0">재료에 맞는 레시피를 찾고 있습니다.</p>
		             </div>
		           </div>`);

       $label.text('추천 결과 조회 중...'); 
       // $label 은 재료를 선택하고 추천 버튼을 눌러보세요. 가 들어가 있는 p 태그임.
       
       $count.text('');
       // $count 은 추천 결과 0개 가 들어가 있는 div 태그

       
       // 6. Spring Boot 서버에 비동기 요청
       $.ajax({
           url: API.recommend, // 레시피 추천 요청 URL  /recipes/recommend 임.  
           type: 'POST',
           contentType: 'application/json; charset=UTF-8',
           data: JSON.stringify(requestData),
         /*
           예를 들면
           data: "{
           		 "ingredients": ["소고기", "돼지고기", "닭고기"]
       		   }"
         */
           dataType: 'json',
           
        // ▣ CSRF AJAX 사용시 설정 및 실행하기
  		/* beforeSend: function(xhr) {  
			xhr.setRequestHeader(header, token);
			// 데이터를 전송하기 전에 헤더에 csrf값을 넣어준다.
        }, */
           
           // 7. 서버 요청 성공
           success: function (data) {
            // Spring Boot: List<Map<String, Object>> -> JSON 배열
           	
           //	console.log(JSON.stringify(data));
           /*	
               [{"rcp_parts_dtls":"소고기(100g), 소금(0.5g), 후춧가루(0.02g), 인삼(20g), 올리브오일(5g), 파프리카(20g), 파인애플(30g), 표고버섯(20g), 대파(30g), 토마토(20g), 베이컨(30g), 마늘(20g), 꼬치(3개)\n[소스]\n유자청(50g), 저염간장(10g), 레몬(10g), 설탕(10g)",
                 "info_car":"24.3",
                 "distance":0.30450278741273884,
                 "att_file_no_main":"http://www.foodsafetykorea.go.kr/uploadimg/cook/10_00490_2.png",
                 "info_fat":"20.3",
                 "info_eng":"412.3",
                 "rcp_nm":"소고기꼬치구이",
                 "info_na":"284.3",
                 "rcp_seq":"490",
                 "rcp_pat2":"반찬",
                 "info_wgt":"",
                 "similarity":0.6954972125872612,
                 "haveIngredients":["소고기","베이컨"],
                 "missingIngredients":["소금","후춧가루","인삼","올리브오일","파프리카","파인애플","표고버섯","대파","토마토","마늘","꼬치","유자청","저염간장","레몬","설탕"],
                 "rcp_way2":"굽기",
                 "info_pro":"33.2",
                 "matchRate":12},
                 {"rcp_parts_dtls":"소고기(100g), 돼지고기(100g), 토마토(50g), 양파(30g), 찹쌀가루(50g), 달걀(1개), 순두부(20g), 유자청(20g), 소금(0.2g), 후춧가루(0.01g)",
                  "info_car":"18",
                  "distance":0.3200298449713046,
                  "att_file_no_main":"http://www.foodsafetykorea.go.kr/uploadimg/cook/10_00619_2.png",
                  "info_fat":"13",
                  "info_eng":"290.9",
                  "rcp_nm":"동글동글도넛",
                  "info_na":"58.9",
                  "rcp_seq":"619",
                  "rcp_pat2":"반찬",
                  "info_wgt":"",
                  "similarity":0.6799701550286954,
                  "haveIngredients":["소고기","돼지고기"],
                  "missingIngredients":["토마토","양파","찹쌀가루","달걀","순두부","유자청","소금","후춧가루"],
                  "rcp_way2":"굽기",
                  "info_pro":"25.4",
                  "matchRate":20}]              
           */
           
			/*
			--------------------------------------------------------
			  Java 자료형	                      JavaScript에서 받는 형태
			--------------------------------------------------------
			  List<Map<String, Object>>	      Array
			  Map<String, Object>	          Object
			  List<String>	                  Array
			  String	                      String (JSON 문자열 값인 경우)
			*/
            
			// 서버에서 전달받은 레시피 목록
            const recipes = data;

            // 서버 응답 형식 검사
            /*
               Array.isArray(data) : 배열인지 검사
                                     data가 배열인지 검사하여 true 또는 false를 반환합니다.
                  Array.isArray([1, 2, 3]);     // true
                  Array.isArray({name: '감자'}); // false
                  Array.isArray(null);          // false                      
            */
            if (!Array.isArray(recipes)) {
                showRecommendError('서버의 레시피 응답 형식이 올바르지 않습니다.');
                return;
            }

            // 추천 레시피가 없는 경우
            if (recipes.length === 0) {
                $results.html( emptyState('추천 레시피가 없습니다.', '다른 재료를 선택해 보세요.') );
                $label.text('재료를 선택하고 추천 버튼을 눌러보세요.');
                $count.text('추천 결과 0개');
                return;
            }

            // 추천 레시피 화면 출력
            try {
                renderRecipes(recipes);

                $label.text('선택한 재료를 기준으로 AI가 추천한 결과입니다.');
                $count.text('추천 결과 ' + recipes.length + '개');

            } catch (error) {
                console.error('레시피 출력 오류:', error);
                showRecommendError(error.message);
            }
           },

           // 8. 서버 요청 실패
           error: function (xhr, textStatus, errorThrown) {

               console.error('레시피 추천 오류:', xhr);

               const message = xhr.responseJSON?.message
                   || errorThrown
                   || textStatus
                   || '서버 요청 중 오류가 발생했습니다.';
               // xhr.responseJSON?.message 은 xhr.responseJSON 이 null 또는 undefined가 아니라면 xhr.responseJSON.message 를 사용합니다.
               // xhr.responseJSON.message 이 null 또는 undefined 와 같은 falsy 이라면 errorThrown 를 사용합니다.
               // errorThrown 이 null 또는 undefined 와 같은 falsy 이라면 textStatus 를 사용합니다.
               // textStatus 가 null 또는 undefined  와 같은 falsy 이라면 '서버 요청 중 오류가 발생했습니다.' 을 사용합니다.

               showRecommendError(message);
           },

           // 9. 서버 요청 종료
           complete: function () {
			   $button.prop('disabled', false).text('레시피 추천받기');
           }
       });

       
       // 10. 오류 화면 출력 함수
       function showRecommendError(message) {

           $results.html(`<div class="col-12"><div class="alert alert-danger">
               <strong>레시피 추천에 실패했습니다.</strong>
               <p class="small mb-2 mt-2">${escapeHtml(String(message))}</p>
               <button type="button" class="btn btn-outline-danger btn-sm"
                       id="retryRecommendBtn">다시 시도</button>
               </div></div>`);

           $label.text('추천 결과 조회 실패');
           $count.text('');
       }
       
   }// end of function recommendRecipes()------------------------------------------
   
   

   function formatIngredients(value) {
       return Array.isArray(value) ? value.join(', ') : '';
   }
   
   
   // 추천 레시피를 화면에 출력해주는 함수
   function renderRecipes(recipes) {
       const $results = $('div[id="recipeResults"]').empty();
       
       $.each(recipes, function (_, recipe) {
           const id = recipe.rcp_seq ?? '';
           const name = recipe.rcp_nm ?? '이름 없는 레시피';
           const method = recipe.rcp_way2 ?? '';
           const category = recipe.rcp_pat2 ?? '';
           const image = recipe.att_file_no_main ?? '';
           const have = formatIngredients(recipe.haveIngredients);
           const missing = formatIngredients(recipe.missingIngredients);
           const match = Number(recipe.matchRate ?? 0);
           const rate = Number.isFinite(match) ? Math.max(0, Math.min(100, match)) : 0;
           const card = `<div class="col-12"><article class="card recipe-card mb-3"><div class="row g-0">
               ${image ? `<div class="col-4"><img src="${escapeHtml(image)}"
                   class="img-fluid rounded-start h-100 recipe-image"
                   style="object-fit:cover;min-height:160px;width:100%;"
                   alt="${escapeHtml(name)}" loading="lazy"></div>` : ''}
               <div class="${image ? 'col-8' : 'col-12'}"><div class="card-body">
               <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                   <h5 class="card-title mb-0">${escapeHtml(name)}</h5>
                   <span class="badge rounded-pill text-bg-success flex-shrink-0">일치율 ${rate}%</span></div>
               <p class="card-text text-secondary small mb-3">${escapeHtml(category)}${category && method ? ' · ' : ''}${escapeHtml(method)}</p>
               <div class="mb-3"><div class="d-flex justify-content-between small mb-1">
                   <span>재료 일치율</span><span class="fw-semibold">${rate}%</span></div>
                   <div class="progress" style="height:8px" role="progressbar" aria-label="재료 일치율"
                       aria-valuenow="${rate}" aria-valuemin="0" aria-valuemax="100">
                       <div class="progress-bar bg-success" style="width:${rate}%"></div></div></div>
               <div class="mb-2"><div class="small fw-bold text-success mb-1">✓ 보유 재료</div>
                   <div class="small">${have ? escapeHtml(have) : '보유 재료 정보가 없습니다.'}</div></div>
               <div class="mb-3"><div class="small fw-bold text-warning mb-1">＋ 부족한 재료</div>
                   <div class="small">${missing ? escapeHtml(missing) : '부족한 재료가 없습니다.'}</div></div>
               <button type="button" class="btn btn-outline-success btn-sm"
                   data-detail-id="${escapeHtml(id)}">조리 방법 보기</button>
               </div></div></div></article></div>`;
           $results.append(card);
       });
       // "조리 방법 보기" 버튼을 클릭하면 발생되어지는 이벤트 처리는 473 라인에 있는 $('div[id="recipeResults"]').on('click', 'button[data-detail-id]', function () {} ) 임
       
       // 이미지 로딩에 실패한 경우 해당 이미지를 화면에서 숨기는 함수 호출
       hideBrokenImages($results);
       
   }// end of function renderRecipes(recipes) {}---------------------------------------
   

   // Bootstrap 5 모달은 jQuery 플러그인이 아니므로 Bootstrap API를 사용
   let modalInstance = null;
   
   function showDetailModal() {
       if (!modalInstance) {
           modalInstance = bootstrap.Modal.getOrCreateInstance($('div[id="recipeDetailModal"]')[0]);
       }
       modalInstance.show();
   }
   
   
   // "조리 방법 보기" 버튼 클릭시 호출 되는 함수 
   async function loadRecipeDetail(id) { // id 는 490, 512, 619 같은 값이 들어온다. 
   	                                  // 이것은 recipe 테이블에 있는 rcp_seq 컬럼의 값임.  

       showDetailModal();
       
       try {
           const data = await requestJson(API.detail(id)); 
           // API.detail(id) 은 return '/recipes/' + encodeURIComponent(id); 이다. 
           // id 는 490, 512, 619 와 같은 값이 들어오는 데, 이것은 recipe 테이블에 있는 rcp_seq 컬럼의 값임. 
           // 예를 들면 API.detail(490) 은 '/recipes/490'; 이다.
        // const data = await requestJson('/recipes/490'); 이 되어진다. 
        
        /* JavaScript의 async 함수(비동기 함수)에서 사용하는 await는 비동기 작업의 결과가 나올 때까지 기다린다는 의미입니다.
           정확하게는 비동기 작업을 동기 방식처럼 순서대로 처리할 수 있도록 해주는 키워드입니다.
           -------------------------------------------------------------------------------------
            키워드    의미                       역할
           ------------------------------------------------------------------------------------- 
            async   비동기 함수 선언              함수가 항상 Promise를 반환하도록 함
            await   비동기 결과 나올때 까지 대기     Promise가 처리될 때까지 현재 async 함수의 실행을 일시 중단함
           -------------------------------------------------------------------------------------- 
           
           일반적인 JavaScript 함수 내부에서 await를 사용하려면 반드시 async를 선언해야 합니다.
           await는 일반 함수 내부에서 사용할 수 없기 때문입니다.
           async 가 없는 JavaScript 함수 내부에서 await를 사용하면 오류가 발생합니다.
        */
           console.log(data);
	 /*
		{recipe: {…}}
		
		recipe: 
			att_file_no_main: "http://www.foodsafetykorea.go.kr/uploadimg/cook/10_00490_2.png"
		    att_file_no_mk: "http://www.foodsafetykorea.go.kr/uploadimg/cook/10_00490_1.png"
		    embedding: null
		    embedding_text: null
		    hash_tag: ""
		    info_car: "24.3"
		    info_eng: "412.3"
		    info_fat: "20.3"
		    info_na: "284.3"
		    info_pro: "33.2"
		    info_wgt: ""
		    manual01: "1. 소고기는 포를 두툼하게 떠서, 소금과\n후춧가루를 뿌려 숙성을 시킨다."
		    manual02: "2. 인삼은 뇌두를 잘라 씻어 약 2cm\n두께로 썰고, 파인애플과 파프리카도\n두툼하게 썰고, 표고버섯과 대파,\n토마토를 썰어 준비하고, 베이컨도\n2cm 길이로 썰어 준비한다."
		    manual03: "3. 팬에 기름 없이 파인애플과 파프리카를\n먼저 굽는다."
		    manual04: "4. 잘라놓은 인삼은 올리브오일을 살짝\n넣고 굽는다."
		    manual05: "5. 마늘은 썰어 굽고, 준비한 재료를\n꼬치에 차례로 꽂아 프라이팬 또는\n직화로 구워 담는다."
		    manual06: "6. 유자청에 저염간장과 레몬, 설탕을\n넣고 골고루 섞어 구워 놓은 소고기\n꼬지에 올려 완성한다."
		    manual07: ""
		    manual08: ""
		    manual09: ""
		    manual10: ""
		    manual11: ""
		    manual12: ""
		    manual13: ""
		    manual14: ""
		    manual15: ""
		    manual16: ""
		    manual17: ""
		    manual18: ""
		    manual19: ""
		    manual20: ""
		    manual_img01: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_1.png"
		    manual_img02: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_2.png"
		    manual_img03: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_3.png"
		    manual_img04: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_4.png"
		    manual_img05: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_5.png"
		    manual_img06: "http://www.foodsafetykorea.go.kr/uploadimg/cook/20_00490_6.png"
		    manual_img07: ""
		    manual_img08: ""
		    manual_img09: ""
		    manual_img10: ""
		    manual_img11: ""
		    manual_img12: ""
		    manual_img13: ""
		    manual_img14: ""
		    manual_img15: ""
		    manual_img16: ""
		    manual_img17: ""
		    manual_img18: ""
		    manual_img19: ""
		    manual_img20: ""
		    rcp_na_tip: "간장이나 고추장 소스 대신 유자소스를 이용하여 나트륨 함량을 줄일 수 있어요"
		    rcp_nm: "소고기꼬치구이"
		    rcp_parts_dtls: "소고기(100g), 소금(0.5g), 후춧가루(0.02g), 인삼(20g), 올리브오일(5g), 파프리카(20g), 파인애플(30g), 표고버섯(20g), 대파(30g), 토마토(20g), 베이컨(30g), 마늘(20g), 꼬치(3개)\n[소스]\n유자청(50g), 저염간장(10g), 레몬(10g), 설탕(10g)"
		    rcp_pat2: "반찬"
		    rcp_seq: "490"
		    rcp_way2: "굽기"                
		*/
           
           renderRecipeDetail(data.recipe);
		
       } catch (error) {
           console.error('조리 상세 조회 오류:', error);
           $('div[id="recipeDetailModalBody"]').html(`<div class="alert alert-danger mb-0">
                                                        조리 정보를 불러오지 못했습니다.
                                                        <p class="small mb-0 mt-2">${escapeHtml(error.message)}</p>
                                                      </div>`);
           $('p[id="recipeDetailModalSubtitle"]').text('조회 실패');
       }
   } // end of async function loadRecipeDetail(id) {}----------------------------------
   
   
   // "조리 방법 보기" 버튼 클릭시  
   /* 모달창에 DB recipe 테이블에 있는 rcp_seq 컬럼의 값에 해당하는
  	     메뉴명(요리명)
        재료 정보 
        저감 조리법 TIP 
        조리 순서 
      를 html 로 출력해주는 함수호출
   */
   function renderRecipeDetail(recipe) {
       const name = recipe.rcp_nm ?? '레시피 상세';  // 메뉴명(요리명)
       const category = recipe.rcp_pat2 ?? '';    // 요리종류
       const method = recipe.rcp_way2 ?? '';      // 조리방법
       const parts = recipe.rcp_parts_dtls ?? ''; // 재료정보
       const tip = recipe.rcp_na_tip ?? '';       // 저감 조리법 TIP
       
       $('h2[id="recipeDetailModalTitle"]').text(name); // 메뉴명(요리명)
       
       $('p[id="recipeDetailModalSubtitle"]').text(`${category} · ${method}`); // 요리종류 · 조리방법 
       
       let v_html = '';
       
       if (parts) { 
       	v_html += `<div class="mb-4">
       	              <h5 class="fw-bold mb-2">🥕 재료 정보</h5>
                         <div class="p-3 rounded bg-light" style="white-space:pre-line">${escapeHtml(String(parts).trim())}</div>
                      </div>`; 
       }
       
       if (tip) { 
       	v_html += `<div class="mb-4">
       	              <h5 class="fw-bold mb-2">💡 저감 조리법 TIP</h5>
                         <div class="p-3 rounded border border-success-subtle" style="white-space:pre-line">${escapeHtml(tip)}</div>
                      </div>`;
       }
       
       let steps = '';
       
       for (let i = 1; i <= 20; i++) {
           const no = String(i).padStart(2, '0');

           const manual = recipe['manual' + no];
           // recipe['manual' + no] 은 객체의 속성값을 출력시 속성명이 고정값이 아닌 변수이라서 .표기법이 아닌 대괄호 표기법을 사용한 것입니다.
           /*
              JavaScript에서 객체의 속성명(Property Name)이 고정되어 있으면 점 표기법(.) 을 사용하고, 
              속성명을 변수나 표현식으로 동적으로 생성해야 한다면 대괄호 표기법([]) 을 사용합니다.
           */
           
           const image = recipe['manual_img' + no];

           // 조리 설명이 없으면 건너뛰기
           if (!manual) continue;

           steps += `
               <div class="manual-step d-flex gap-3 mb-4 pb-3 border-bottom">
                   <img src="${escapeHtml(image || '')}" alt="조리 순서 ${i}"
                        class="img-fluid rounded manual-image"
                        style="width:120px;height:100px;object-fit:cover" loading="lazy">

                   <div class="flex-grow-1">
                       <h6 class="fw-bold">STEP ${i}</h6>
                       <p class="mb-0" style="white-space:pre-line">${escapeHtml(manual)}</p>
                   </div>
               </div>`;
       }// end of for-------------------------------------------------------------------
       
       /*
           <img> 태그
           -------------------------------------------------
		 속성					설명
		-------------------------------------------------
		loading="lazy"		화면에 가까워졌을 때 이미지 로딩
		loading="eager"		화면 표시 여부와 관계없이 즉시 로딩
		속성 생략	기본적으로 	eager와 같은 방식
		
		loading="lazy"는 이미지가 많은 페이지에서 성능을 개선하기 위한 선택적인 속성입니다. 
		현재 레시피 프로그램에서는 유지하는 것을 추천하지만, 제거해도 이미지 출력 기능에는 문제가 없습니다. 
       */
       
       v_html += `<div class="mt-4">
                     <h5 class="fw-bold mb-3">👨‍🍳 조리 순서</h5>
                     ${steps || '<p class="text-secondary">등록된 조리 순서가 없습니다.</p>'} 
                  </div>`;
                
       const $body = $('div[id="recipeDetailModalBody"]').html(v_html);
       
       // 이미지 로딩에 실패한 경우 해당 이미지를 화면에서 숨기는 함수 호출
       hideBrokenImages($body);
       
   }// end of function renderRecipeDetail(recipe)------------------------------
   
   
   // 입력한 검색어로 레시피 추천 요청
   function searchRecipes() {
       
   	// 1. 검색어
   	const keyword = String($('#recipeSearchInput').val() ?? '').trim();

       if (keyword.length < 2) {
           alert('검색어를 두 글자 이상 입력해 주세요.');
           $('#recipeSearchInput').trigger('focus');
           return;
       }

       // 2. 화면 요소
       const $button = $('button[id="recipeSearchButton"]');  // 🔎 레시피 검색 submit 버튼
       const $results = $('div[id="recipeResults"]');  // 추천 레시피 결과물이 보여지는 곳
       const $label = $('p[id="resultsLabel"]');       // 검색어를 입력한 후 레시피 검색 버튼을 눌러주세요. 가 들어가 있는 p 태그 
       const $count = $('div.result-count');           // 검색 결과 0개 가 들어가 있는 div 태그

       const requestData = { keyword: keyword };

       $button.prop('disabled', true).text('검색 중...'); // 🔎 레시피 검색 submit 버튼을 사용하지 못하도록 하고 글자는 검색 중... 으로 바꿈
       
       $results.html(`<div class="col-12">
                        <div class="empty-state">
                           <div class="spinner-border text-success" role="status" aria-label="검색 중"></div>
                           <p class="text-secondary mt-3 mb-0">입력한 검색어에 맞는 레시피를 찾고 있습니다.</p>
                        </div>
                      </div>`);
       
       $label.text('레시피 검색 중...');
       $count.text('');

       $.ajax({
           url: API.search,  // '/recipes/search' 임.
           type: 'POST',
           contentType: 'application/json; charset=UTF-8',
           data: JSON.stringify(requestData),
           dataType: 'json',

        // ▣ CSRF AJAX 사용시 설정 및 실행하기
     		/* beforeSend: function(xhr) {  
   			xhr.setRequestHeader(header, token);
   			// 데이터를 전송하기 전에 헤더에 csrf값을 넣어준다.
           }, */
           
           success: function (data) {
            // Spring Boot: List<Map<String, Object>> -> JSON 배열
               
           console.log(JSON.stringify(data));
           /*	
		       이거 확인해봐야 함 백단 연결 후 확인
           */
           
   			/*
   			--------------------------------------------------------
   			  Java 자료형	                      JavaScript에서 받는 형태
   			--------------------------------------------------------
   			  List<Map<String, Object>>	      Array
   			  Map<String, Object>	          Object
   			  List<String>	                  Array
   			  String	                      String (JSON 문자열 값인 경우)
   			*/
               
   			// 서버에서 전달받은 레시피 목록                
               
               const recipes = data;

   			// 서버 응답 형식 검사
               /*
                  Array.isArray(data) : 배열인지 검사
                                        data가 배열인지 검사하여 true 또는 false를 반환합니다.
                  Array.isArray([1, 2, 3]);     // true
                  Array.isArray({name: '감자'}); // false
                  Array.isArray(null);          // false                      
               */  
               if (!Array.isArray(recipes)) {
                   showSearchError('서버의 레시피 응답 형식이 올바르지 않습니다.');
                   return;
               }

               // 검색 레시피가 없는 경우

			   if (recipes.length === 0) {
			       $results.html( emptyState('추천 레시피가 없습니다.', '다른 재료를 선택하거나 질문을 바꿔 보세요.') );
			       // [수정] HTML 초기 문구에 맞춤
			       $label.text('재료를 선택하고 질문한 뒤 추천 버튼을 눌러보세요.');
			       $count.text('추천 결과 0개');
			       return;
			   }

               // 검색 레시피 화면 출력
               try {
                   renderRecipes(recipes);
                   
				   $label.text(question
				       ? '"' + question + '" 질문과 선택한 재료를 기준으로 AI가 추천한 결과입니다.'
				       : '선택한 재료를 기준으로 AI가 추천한 결과입니다.');
				   
                   $count.text('검색 결과 ' + recipes.length + '개');
                   
               } catch (error) {
                   console.error('레시피 출력 오류:', error);
                   showSearchError(error.message);
               }
           },

           // 서버 요청 실패 
           error: function (xhr, textStatus, errorThrown) {
               console.error('레시피 검색 오류:', xhr);
               showSearchError(xhr.responseJSON?.message || errorThrown || textStatus || '서버 요청 중 오류가 발생했습니다.');
           },

           // 서버 요청 종료
           complete: function () {
               $button.prop('disabled', false)
                      .text('🔎 레시피 검색');
           }
       });

       // 오류 화면 출력 함수
       function showSearchError(message) {
           $results.html(`<div class="col-12">
               <div class="alert alert-danger">
                   <strong>레시피 검색에 실패했습니다.</strong>
                   <p class="small mb-2 mt-2">${escapeHtml(message)}</p>
                   <button type="button" class="btn btn-outline-danger btn-sm" id="retryRecommendBtn">다시 시도</button>
               </div>
           </div>`);
           $label.text('레시피 검색에 실패했습니다.');
           $count.text('');
       }
       
   }// end of function searchRecipes()--------------------------------

