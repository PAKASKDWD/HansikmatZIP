<<<<<<< HEAD
<<<<<<< HEAD
// ▣ CSRF AJAX 사용시 설정 및 실행하기 
// templates/layout/layout_main.html 파일의 meta 태그 안에있는 content를 가져와서 AJAX  beforeSend(데이터를 전송하기전) 에 HTTP Header 를 SET 해야 한다.
const token = $("meta[name='_csrf']").attr("content");
const header = $("meta[name='_csrf_header']").attr("content");
 
const selected = new Map(); 


const ingredients = [
    // 육류 · 가공육
    { name:'소고기',   aliases:['쇠고기'],        icon:'🥩' },
    { name:'돼지고기', aliases:['삼겹살'],        icon:'🍖' },
    { name:'닭고기',   aliases:['닭', '치킨'],    icon:'🍗' },
    { name:'햄',       aliases:['스팸'],          icon:'🥫' },
    { name:'소시지',   aliases:['소세지'],        icon:'🌭' },

    // 해산물 · 해조류
    { name:'생선',     aliases:[],                icon:'🐟' },
    { name:'고등어',   aliases:[],                icon:'🐟' },
    { name:'멸치',     aliases:[],                icon:'🐟' },
    { name:'새우',     aliases:[],                icon:'🦐' },
    { name:'게',       aliases:['꽃게'],          icon:'🦀' },
    { name:'오징어',   aliases:[],                icon:'🦑' },
    { name:'문어',     aliases:[],                icon:'🐙' },
    { name:'굴',       aliases:[],                icon:'🦪' },
    { name:'조개',     aliases:['바지락'],        icon:'🐚' },
    { name:'다시마',   aliases:[],                icon:'🌿' },
    { name:'미역',     aliases:[],                icon:'🌿' },

    // 달걀 · 유제품 · 두부 · 콩
    { name:'달걀',     aliases:['계란'],          icon:'🥚' },
    { name:'우유',     aliases:[],                icon:'🥛' },
    { name:'치즈',     aliases:[],                icon:'🧀' },
    { name:'버터',     aliases:[],                icon:'🧈' },
    { name:'두부',     aliases:[],                icon:'⬜' },
    { name:'콩',       aliases:[],                icon:'🫘' },
    { name:'콩나물',   aliases:[],                icon:'🌱' },

    // 채소 · 버섯 · 김치
    { name:'양파',     aliases:[],                icon:'🧅' },
    { name:'마늘',     aliases:[],                icon:'🧄' },
    { name:'대파',     aliases:['쪽파', '파'],    icon:'🌿' },
    { name:'고추',     aliases:['청양고추'],      icon:'🌶️' },
    { name:'당근',     aliases:[],                icon:'🥕' },
    { name:'가지',     aliases:[],                icon:'🍆' },
    { name:'애호박',   aliases:['호박'],          icon:'🥒' },
    { name:'오이',     aliases:[],                icon:'🥒' },
    { name:'배추',     aliases:[],                icon:'🥬' },
    { name:'무',       aliases:[],                icon:'🫚' },
    { name:'양배추',   aliases:[],                icon:'🥬' },
    { name:'시금치',   aliases:[],                icon:'🥬' },
    { name:'상추',     aliases:[],                icon:'🥬' },
    { name:'청경채',   aliases:[],                icon:'🥬' },
    { name:'깻잎',     aliases:[],                icon:'🌿' },
    { name:'부추',     aliases:[],                icon:'🌿' },
    { name:'김치',     aliases:[],                icon:'🥬' },
    { name:'버섯',     aliases:[],                icon:'🍄' },
    { name:'표고버섯', aliases:[],                icon:'🍄' },
    { name:'피망',     aliases:['파프리카'],      icon:'🫑' },
    { name:'감자',     aliases:[],                icon:'🥔' },
    { name:'고구마',   aliases:[],                icon:'🍠' },
    { name:'옥수수',   aliases:[],                icon:'🌽' },

    // 밥 · 면 · 떡
    { name:'쌀',       aliases:['밥'],            icon:'🍚' },
    { name:'국수',     aliases:['소면', '면'],    icon:'🍜' },
    { name:'당면',     aliases:[],                icon:'🍜' },
    { name:'떡',       aliases:[],                icon:'🍡' }
];
   



const iconLookup = [];
ingredients.forEach(function (item) {
    [item.name].concat(item.aliases).forEach(function (word) {
        iconLookup.push({ word: word, icon: item.icon });
    });
});
iconLookup.sort(function (a, b) { return b.word.length - a.word.length; });
	 

/**
 *     recommend: '/hansikmatzip/recipes/recommend',  // 레시피 추천 요청 URL
 *     detail: function (id) { 
 *     return '/hansikmatzip/recipes/' + encodeURIComponent(id); 
 * 
 */
const API = {
    recommend: '/hansikmatzip/recipes/recommend',  // 레시피 추천 요청 URL
	fridge: '/hansikmatzip/recipes/fridge',        // 내 냉장고 재료 조회/저장 URL
    detail: function (id) { 
    return '/hansikmatzip/recipes/' + encodeURIComponent(id); 
    }   // 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
};


$(function () {
	
    $.each(ingredients, function (_, item) {
    	
		// 객체배열로 만든 재료를 버튼 태그로 만들어주는 코드
		const $button = $('<button type="button" class="ingredient-btn"></button>')
		.attr('data-ingredient-name', item.name)
		.attr('data-ingredient-emoji', item.icon)
		.attr('data-ingredient-alias', item.aliases.join(' '))
		.attr('aria-pressed', 'false');

                 
	     $('<span class="ingredient-emoji"></span>').text(item.icon).appendTo($button);
		 $('<span class="ingredient-name"></span>').text(item.name).appendTo($button);
				
	      $('div[id="ingredientGrid"]').append($button); 
    });
	
	
	filterIngredients();
    
	// 객체배열에서 만든 버튼 클릭 이벤트
    $('div[id="ingredientGrid"]').on('click', '[data-ingredient-name]', function () {
        toggleIngredient($(this).attr('data-ingredient-name'), $(this).attr('data-ingredient-emoji'));
    });
	
	// 속성 중 data-remove 라는 것이 존재함
	// 재료를 추가했을 때 selectedList 에 영역에 존재
	// 해당 속성 삭제하고 renderSelected(); 로 다시 그리기
    $('div[id="selectedList"]').on('click', '[data-remove]', function () {
        selected.delete($(this).attr('data-remove')); // JavaScript Map 인 selected 에서 데이터 삭제 하기
        renderSelected(); 
    });
     
        
	// 검색어 input 태그에 값이 변할 때마다 호출 그래서 해당하는 재료가 있는지 확인하는 것임
    $('input[id="ingredientSearch"]').on('input', filterIngredients);

	// 사용자가 입력한 재료를 추가했을 때 발생하는 이벤트임
	$('button[id="addCustomBtn"]').on('click', addCustomIngredient);
   
	// 위의 코드를 키보드 Enter 쳤을 때 발생시키도록 만든 것
    $('input[id="ingredientSearch"]').on('keydown', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); addCustomIngredient(); }
    });
    
    // selected 는 map이여서 .clear를 하면 모든 객체가 사라짐
	// 이후 다시 그려서 사용자에게 보여주기
    $('button[id="clearAllBtn"]').on('click', function () { 
    	selected.clear();  
    	renderSelected();  
    });
	
	// 냉장고 저장 버튼 클릭 시 DB 동기화
	$('button[id="saveFridgeBtn"]').on('click', saveFridgeIngredients);

	// 레시피 추천을 위한 이벤트 발생
	$('form[id="recipeSearchForm"]').on('submit', function (event) {
	    event.preventDefault();  // 현재 form 태그로 감싸져 있는데 페이지를 reload 하지 않고 Ajax 로 보여주기 위한것
		recommendRecipes();
	});


	$('div[id="quickQuestionList"]').on('click', 'button[data-question]', function () {
	    $('input[id="recipeSearchInput"]').val($(this).attr('data-question')).trigger('focus');
	});
	
	// 페이지 최초 진입 시 저장된 내 냉장고 재료 불러오기
	loadFridgeIngredients();
	
});// end of $(function () {})=============================================================



   function normalize(value) {
       return String(value ?? '').replace(/\s/g, '');
   }

   function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')   // & → &amp;
        .replace(/</g, '&lt;')    // < → &lt;
        .replace(/>/g, '&gt;')    // > → &gt;
        .replace(/"/g, '&quot;')  // " → &quot;
        .replace(/'/g, '&#39;');  // ' → &#39;
}

function guessEmoji(name) {
    let result = '🥗';  // 기본 이모지. 이모지는 이미지가 아니라 문자열 타입이다.

    name = String(name ?? ''); 

    
    $.each(iconLookup, function (_, item) {
        if (name.includes(item.word)) {
            result = item.icon;
            return false;  // break; 와 같은 기능이다.
        }
    });

    return result;
}

/**
* 검색어를 입력했을 때 존재하면 해당 재료 버튼을 보여주고 재료 개수 Count 를 변환
* 
*/
   function filterIngredients() {
       const keyword = normalize($('input[id="ingredientSearch"]').val());  // 재료 검색어
       let count = 0;  
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {
           const $button = $(this);
		   const target = normalize($button.attr('data-ingredient-name') + ' ' + $button.attr('data-ingredient-alias'));
		   const visible = target.includes(keyword);
            
           $button.prop('hidden', !visible); 
		   
           if (visible) count++; 
       }); 
       $('span[id="ingredientResultCount"]').text(count + '개');
   }
   
/**
* 재료 추가 버튼 즉, 재료 div 태그를 클릭하면 span 태그와 삭제 버튼을 만들어주는 함수
* 
*/
   function renderSelected() {
       const values = Array.from(selected.values());   
  
       
       $('span[id="selectedCount"]').text(values.length);  
       const $list = $('div[id="selectedList"]').empty();  
       
       if (values.length === 0) {
            $('<span class="text-secondary small py-2" id="selectedEmpty"></span>')
               .text('선택한 재료가 여기에 표시돼요.').appendTo($list);
       }
       
       $.each(values, function (_, item) {
       	const $chip = $('<span class="selected-chip"></span>');
           $('<span class="emoji"></span>').text(item.emoji).appendTo($chip); 
           $('<span></span>').text(item.name).appendTo($chip); 
           
           // 삭제 버튼 생성
           $('<button type="button" class="remove-chip">×</button>')
               .attr('data-remove', item.key)
               .attr('aria-label', item.name + ' 삭제').appendTo($chip); 
			              
           $list.append($chip); 
		   
       });// end of $.each(values, function (_, item) {})----------------------
       
       
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {	
           const $button = $(this);
           const active = selected.has(normalize($button.attr('data-ingredient-name')));

           $button.toggleClass('selected', active).attr('aria-pressed', String(active));
 
       });// end of $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {})-------------
       
       
   }// end of function renderSelected()-------------------------------------------------------


/**
 * 사용자의 재로 저장 공간인 selected에 존재한다면 삭제,
 * 존재하지 않는다면 추가
 * 
 * @param {string} name - 재료 이름
 * @param {string} emoji - 이모티콘 
 */
   function toggleIngredient(name, emoji) {
       const key = normalize(name); 
       if (selected.has(key)) {  
       	selected.delete(key); 
       }
       else {
       	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: emoji || guessEmoji(name) 
       		              });
            }
       
       renderSelected();
       
   }// end of function toggleIngredient(name, emoji)---------------------------
   
   

   /**
	* 사용자가 입력한 재료를 selected에 추가, 이미 선택된 재료면 중복 추가 안 함
	* key == name 임
    */
    function addCustomIngredient() {
       const $input = $('input[id="ingredientSearch"]');  
       const name = String($input.val()).trim();  
       
       if (!name) {  
        	$input.val('').trigger('focus');
			
       	return; 
       }
	   
	   // 재료는 영어, 숫자 등으로 이루어진 문자열 불가능
	   // 오직 한국어로만 가능함
	   if (!/^[가-힣\s]+$/.test(name)) {
	       alert('재료는 완성된 한글로만 입력해 주세요.');
	       $input.trigger('focus');
	       return;
	   }
       
       const key = normalize(name); 
       
       if (!selected.has(key)) {
        	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: guessEmoji(name) });
       }
       
       $input.val(''); 
	   filterIngredients();
	   
       
       renderSelected(); 
      
       
   }// end of function addCustomIngredient()-----------------------------------
   
   
   
   function hideBrokenImages($container) {
       $container.find('img.recipe-image, img.manual-image').on('error', function () {
           $(this).hide();
       });
   }

   

/**
 * 추천 레시피가 없을 경우 사용자에게 보여지는 텍스트
 * 
 * @param {string} title - 타이틀 상단(ex.존재하지 않습니다.)
 * @param {string} description - 구체적인 내용 
 */
   function emptyState(title, description) {
       return `<div class="col-12">
                  <div class="empty-state">
                     <div class="empty-icon">🍲</div>
                     <h3 class="h6 fw-bold text-dark">${escapeHtml(title)}</h3>
                     <p class="small mb-0">${escapeHtml(description)}</p>
                  </div>
               </div>`;
   }


	/**
	 * 재료 추천하기를 눌렀을 때 서버에 요청을 보내는 함수
	 */
   function recommendRecipes() {

        if (selected.size === 0) {
           alert('재료를 한 개 이상 선택해 주세요.');
           return;
       }

     
       const question = String($('input[id="recipeSearchInput"]').val() ?? '').trim();

       
       const $button = $('button[id="recipeSearchButton"]');  
       const $results = $('div[id="recipeResults"]'); 
       const $label = $('p[id="resultsLabel"]');  
       const $count = $('div.result-count');  

       
	   const requestData = {
	       ingredients: Array.from(selected.values()).map(function (item) {
	           return item.name;
	       }),
	       
	       question: question
	   };
              

       $button.prop('disabled', true).text('추천 중...');

       

       $results.html(`<div class="col-12">
                        <div class="empty-state">
		                <div class="spinner-border text-success" role="status" aria-label="로딩 중"></div>
		                <p class="text-secondary mt-3 mb-0">재료에 맞는 레시피를 찾고 있습니다.</p>
		             </div>
		           </div>`);

       $label.text('추천 결과 조회 중...'); 
       
       $count.text('');

       
       $.ajax({
           url: API.recommend, 
           type: 'POST',
           contentType: 'application/json; charset=UTF-8',
           data: JSON.stringify(requestData),
           dataType: 'json',
           
        // ▣ CSRF AJAX 사용시 설정 및 실행하기
  		beforeSend: function(xhr) {  
			xhr.setRequestHeader(header, token);
			// 데이터를 전송하기 전에 헤더에 csrf값을 넣어준다.
        }, 
           

           success: function (data) {

            const recipes = data;

             if (!Array.isArray(recipes)) {
                showRecommendError('서버의 레시피 응답 형식이 올바르지 않습니다.');
                return;
            }

         
            if (recipes.length === 0) {
               
                $results.html( emptyState('추천 레시피가 없습니다.', '다른 재료를 선택하거나 질문을 바꿔 보세요.') );
                
                $label.text('재료를 선택하고 질문한 뒤 추천 버튼을 눌러보세요.');
                $count.text('추천 결과 0개');
                return;
            }

           
            try {
                renderRecipes(recipes);

                $label.text(question
                    ? '"' + question + '" 질문과 선택한 재료를 기준으로 AI가 추천한 결과입니다.'
                    : '선택한 재료를 기준으로 AI가 추천한 결과입니다.');
                $count.text('추천 결과 ' + recipes.length + '개');

            } catch (error) {
                console.error('레시피 출력 오류:', error);
                showRecommendError(error.message);
            }
           },


           error: function (xhr, textStatus, errorThrown) {

               console.error('레시피 추천 오류:', xhr);

               const message = xhr.responseJSON?.message
                   || errorThrown
                   || textStatus
                   || '서버 요청 중 오류가 발생했습니다.';
 
               showRecommendError(message);
           },

           
           complete: function () {

			   $button.prop('disabled', false).text('레시피 추천받기');
           }
       });

       
       function showRecommendError(message) {

           $results.html(`<div class="col-12"><div class="alert alert-danger">
               <strong>레시피 추천에 실패했습니다.</strong>
               <p class="small mb-2 mt-2">${escapeHtml(String(message))}</p>
               </div></div>`);

           $label.text('추천 결과 조회 실패');
           $count.text('');
       }
       
   }// end of function recommendRecipes()------------------------------------------
   
   
/**
 * 배열을 문자열로 바꿔주는 함수
 */
   function formatIngredients(value) {
       return Array.isArray(value) ? value.join(', ') : '';
   }
   

   /**
	* 추천받은 레시피를 렌더링
	* 
	* @param {Array} recipes - 서버로부터 전달받은 레시피 배열 
    */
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

           // why: AI 서버(8004)가 생성해 준 레시피별 추천 이유(recommendReason)를 화면에 표시하기 위함
           // how: null/공백 방어 후 trim 처리하고, 출력 시 escapeHtml()로 XSS를 방지함
           // what we want: 추천 이유가 있을 때만 카드 상단에 강조 박스로 자연스럽게 노출
           const reason = String(recipe.recommendReason ?? '').trim();

           // why: 사용자 요청에 따라 재료 일치율(%) UI를 숨기고, HTML의 버튼/테마 색상(primary)과 톤을 맞추기 위함
           // how: 일치율 배지·프로그레스 바를 제거하고, 기존 success(초록) 클래스를 primary 계열로 변경
           // what we want: 페이지 전체 색감과 이질감 없는 깔끔한 추천 레시피 카드
           const card = `<div class="col-12"><article class="card recipe-card mb-3"><div class="row g-0">
               ${image ? `<div class="col-4"><img src="${escapeHtml(image)}"
                   class="img-fluid rounded-start h-100 recipe-image"
                   style="object-fit:cover;min-height:160px;width:100%;"
                   alt="${escapeHtml(name)}" loading="lazy"></div>` : ''}
               <div class="${image ? 'col-8' : 'col-12'}"><div class="card-body">
               <div class="mb-2">
                   <h5 class="card-title mb-0">${escapeHtml(name)}</h5>
               </div>
               <p class="card-text text-secondary small mb-3">${escapeHtml(category)}${category && method ? ' · ' : ''}${escapeHtml(method)}</p>
               ${reason ? `<div class="bg-light border-start border-4 border-primary rounded-end p-2 mb-3">
                   <div class="small fw-bold text-primary mb-1">AI 추천 이유</div>
                   <div class="small text-dark">${escapeHtml(reason)}</div>
               </div>` : ''}
               <div class="mb-2"><div class="small fw-bold text-primary mb-1">✓ 보유 재료</div>
                   <div class="small">${have ? escapeHtml(have) : '보유 재료 정보가 없습니다.'}</div></div>
               <div class="mb-3"><div class="small fw-bold text-warning mb-1">＋ 부족한 재료</div>
                   <div class="small">${missing ? escapeHtml(missing) : '부족한 재료가 없습니다.'}</div></div>
               ${id ? `<a href="${escapeHtml(API.detail(id))}"
                   class="btn btn-outline-primary btn-sm">해당 레시피로 이동하기</a>` : ''}
               </div></div></div></article></div>`;
           $results.append(card);
       });

       hideBrokenImages($results);
       
   }// end of function renderRecipes(recipes) {}---------------------------------------
   
   
   /**
    * 페이지 진입 시 로그인한 회원의 저장된 냉장고 재료를 불러와 selected에 복원
    */
   function loadFridgeIngredients() {
       // 새로고침이나 재방문 시 DB에 저장된 냉장고 재료를 자동으로 복원하기 위함
       // GET /recipes/fridge 호출 후 각 재료명을 selected Map에 채우고 renderSelected()로 UI 갱신
       // 저장해 둔 재료가 칩과 아이콘 선택 상태에 그대로 표시됨
       $.ajax({
           url: API.fridge,
           type: 'GET',
           dataType: 'json',
           success: function (data) {
               if (!Array.isArray(data)) {
                   return;
               }
               selected.clear();
               $.each(data, function (_, rawName) {
                   const name = String(rawName ?? '').trim();
                   if (!name) {
                       return;
                   }
                   const key = normalize(name);
                   if (!selected.has(key)) {
                       selected.set(key, {
                           key: key,
                           name: name,
                           emoji: guessEmoji(name)
                       });
                   }
               });
               renderSelected();
           },
           error: function (xhr) {
               console.error('냉장고 재료 조회 실패:', xhr);
           }
       });
   }

   /**
    * 현재 선택된 재료(selected)를 DB에 동기화 저장
    */
   function saveFridgeIngredients() {
       // 사용자가 고른 재료(0개 포함)를 DB의 tbl_refrigerator와 1:1로 동기화하기 위함
       // Spring Security CSRF 헤더를 포함해 POST /recipes/fridge로 현재 재료 배열 전송
       // 저장 완료 후 새로고침해도 동일한 냉장고 재료가 유지됨
       const $btn = $('button[id="saveFridgeBtn"]');
       const list = Array.from(selected.values()).map(function (item) {
           return item.name;
       });

       $btn.prop('disabled', true).text('저장 중...');

       $.ajax({
           url: API.fridge,
           type: 'POST',
           contentType: 'application/json; charset=UTF-8',
           data: JSON.stringify({ ingredients: list }),
           dataType: 'json',
           beforeSend: function (xhr) {
               xhr.setRequestHeader(header, token);
           },
           success: function (res) {
               const count = res?.savedCount ?? list.length;
               if (count === 0) {
                   alert('냉장고가 비워졌습니다.');
               } else {
                   alert('내 냉장고에 ' + count + '개의 재료가 저장되었습니다.');
               }
           },
           error: function (xhr) {
               console.error('냉장고 재료 저장 실패:', xhr);
               alert('냉장고 재료 저장 중 오류가 발생했습니다.');
           },
           complete: function () {
               $btn.prop('disabled', false).text('냉장고 저장');
           }
       });
   }
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
// ▣ CSRF AJAX 사용시 설정 및 실행하기 
// templates/layout/layout_main.html 파일의 meta 태그 안에있는 content를 가져와서 AJAX  beforeSend(데이터를 전송하기전) 에 HTTP Header 를 SET 해야 한다.
const token = $("meta[name='_csrf']").attr("content");
const header = $("meta[name='_csrf_header']").attr("content");
 
const selected = new Map(); 


const ingredients = [
    // 육류 · 가공육
    { name:'소고기',   aliases:['쇠고기'],        icon:'🥩' },
    { name:'돼지고기', aliases:['삼겹살'],        icon:'🍖' },
    { name:'닭고기',   aliases:['닭', '치킨'],    icon:'🍗' },
    { name:'햄',       aliases:['스팸'],          icon:'🥫' },
    { name:'소시지',   aliases:['소세지'],        icon:'🌭' },

    // 해산물 · 해조류
    { name:'생선',     aliases:[],                icon:'🐟' },
    { name:'고등어',   aliases:[],                icon:'🐟' },
    { name:'멸치',     aliases:[],                icon:'🐟' },
    { name:'새우',     aliases:[],                icon:'🦐' },
    { name:'게',       aliases:['꽃게'],          icon:'🦀' },
    { name:'오징어',   aliases:[],                icon:'🦑' },
    { name:'문어',     aliases:[],                icon:'🐙' },
    { name:'굴',       aliases:[],                icon:'🦪' },
    { name:'조개',     aliases:['바지락'],        icon:'🐚' },
    { name:'다시마',   aliases:[],                icon:'🌿' },
    { name:'미역',     aliases:[],                icon:'🌿' },

    // 달걀 · 유제품 · 두부 · 콩
    { name:'달걀',     aliases:['계란'],          icon:'🥚' },
    { name:'우유',     aliases:[],                icon:'🥛' },
    { name:'치즈',     aliases:[],                icon:'🧀' },
    { name:'버터',     aliases:[],                icon:'🧈' },
    { name:'두부',     aliases:[],                icon:'⬜' },
    { name:'콩',       aliases:[],                icon:'🫘' },
    { name:'콩나물',   aliases:[],                icon:'🌱' },

    // 채소 · 버섯 · 김치
    { name:'양파',     aliases:[],                icon:'🧅' },
    { name:'마늘',     aliases:[],                icon:'🧄' },
    { name:'대파',     aliases:['쪽파', '파'],    icon:'🌿' },
    { name:'고추',     aliases:['청양고추'],      icon:'🌶️' },
    { name:'당근',     aliases:[],                icon:'🥕' },
    { name:'가지',     aliases:[],                icon:'🍆' },
    { name:'애호박',   aliases:['호박'],          icon:'🥒' },
    { name:'오이',     aliases:[],                icon:'🥒' },
    { name:'배추',     aliases:[],                icon:'🥬' },
    { name:'무',       aliases:[],                icon:'🫚' },
    { name:'양배추',   aliases:[],                icon:'🥬' },
    { name:'시금치',   aliases:[],                icon:'🥬' },
    { name:'상추',     aliases:[],                icon:'🥬' },
    { name:'청경채',   aliases:[],                icon:'🥬' },
    { name:'깻잎',     aliases:[],                icon:'🌿' },
    { name:'부추',     aliases:[],                icon:'🌿' },
    { name:'김치',     aliases:[],                icon:'🥬' },
    { name:'버섯',     aliases:[],                icon:'🍄' },
    { name:'표고버섯', aliases:[],                icon:'🍄' },
    { name:'피망',     aliases:['파프리카'],      icon:'🫑' },
    { name:'감자',     aliases:[],                icon:'🥔' },
    { name:'고구마',   aliases:[],                icon:'🍠' },
    { name:'옥수수',   aliases:[],                icon:'🌽' },

    // 밥 · 면 · 떡
    { name:'쌀',       aliases:['밥'],            icon:'🍚' },
    { name:'국수',     aliases:['소면', '면'],    icon:'🍜' },
    { name:'당면',     aliases:[],                icon:'🍜' },
    { name:'떡',       aliases:[],                icon:'🍡' }
];
   



const iconLookup = [];
ingredients.forEach(function (item) {
    [item.name].concat(item.aliases).forEach(function (word) {
        iconLookup.push({ word: word, icon: item.icon });
    });
});
iconLookup.sort(function (a, b) { return b.word.length - a.word.length; });
	 

/**
 *     recommend: '/hansikmatzip/recipes/recommend',  // 레시피 추천 요청 URL
 *     detail: function (id) { 
 *     return '/hansikmatzip/recipes/' + encodeURIComponent(id); 
 * 
 */
const API = {
    recommend: '/hansikmatzip/recipes/recommend',  // 레시피 추천 요청 URL
    detail: function (id) { 
    return '/hansikmatzip/recipes/' + encodeURIComponent(id); 
    }   // 레시피 ID(recipe 테이블의 rcp_seq 컬럼의 값임)를 전달받아 상세 조회 요청 URL
};


$(function () {
	
    $.each(ingredients, function (_, item) {
    	
		// 객체배열로 만든 재료를 버튼 태그로 만들어주는 코드
		const $button = $('<button type="button" class="ingredient-btn"></button>')
		.attr('data-ingredient-name', item.name)
		.attr('data-ingredient-emoji', item.icon)
		.attr('data-ingredient-alias', item.aliases.join(' '))
		.attr('aria-pressed', 'false');

                 
	     $('<span class="ingredient-emoji"></span>').text(item.icon).appendTo($button);
		 $('<span class="ingredient-name"></span>').text(item.name).appendTo($button);
				
	      $('div[id="ingredientGrid"]').append($button); 
    });
	
	
	filterIngredients();
    
	// 객체배열에서 만든 버튼 클릭 이벤트
    $('div[id="ingredientGrid"]').on('click', '[data-ingredient-name]', function () {
        toggleIngredient($(this).attr('data-ingredient-name'), $(this).attr('data-ingredient-emoji'));
    });
	
	// 속성 중 data-remove 라는 것이 존재함
	// 재료를 추가했을 때 selectedList 에 영역에 존재
	// 해당 속성 삭제하고 renderSelected(); 로 다시 그리기
    $('div[id="selectedList"]').on('click', '[data-remove]', function () {
        selected.delete($(this).attr('data-remove')); // JavaScript Map 인 selected 에서 데이터 삭제 하기
        renderSelected(); 
    });
     
        
	// 검색어 input 태그에 값이 변할 때마다 호출 그래서 해당하는 재료가 있는지 확인하는 것임
    $('input[id="ingredientSearch"]').on('input', filterIngredients);

	// 사용자가 입력한 재료를 추가했을 때 발생하는 이벤트임
	$('button[id="addCustomBtn"]').on('click', addCustomIngredient);
   
	// 위의 코드를 키보드 Enter 쳤을 때 발생시키도록 만든 것
    $('input[id="ingredientSearch"]').on('keydown', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); addCustomIngredient(); }
    });
    
    // selected 는 map이여서 .clear를 하면 모든 객체가 사라짐
	// 이후 다시 그려서 사용자에게 보여주기
    $('button[id="clearAllBtn"]').on('click', function () { 
    	selected.clear();  
    	renderSelected();  
    });

	// 레시피 추천을 위한 이벤트 발생
	$('form[id="recipeSearchForm"]').on('submit', function (event) {
	    event.preventDefault();  // 현재 form 태그로 감싸져 있는데 페이지를 reload 하지 않고 Ajax 로 보여주기 위한것
		recommendRecipes();
	});


	$('div[id="quickQuestionList"]').on('click', 'button[data-question]', function () {
	    $('input[id="recipeSearchInput"]').val($(this).attr('data-question')).trigger('focus');
	});
	
});// end of $(function () {})=============================================================



   function normalize(value) {
       return String(value ?? '').replace(/\s/g, '');
   }

   function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')   // & → &amp;
        .replace(/</g, '&lt;')    // < → &lt;
        .replace(/>/g, '&gt;')    // > → &gt;
        .replace(/"/g, '&quot;')  // " → &quot;
        .replace(/'/g, '&#39;');  // ' → &#39;
}

function guessEmoji(name) {
    let result = '🥗';  // 기본 이모지. 이모지는 이미지가 아니라 문자열 타입이다.

    name = String(name ?? ''); 

    
    $.each(iconLookup, function (_, item) {
        if (name.includes(item.word)) {
            result = item.icon;
            return false;  // break; 와 같은 기능이다.
        }
    });

    return result;
}

/**
* 검색어를 입력했을 때 존재하면 해당 재료 버튼을 보여주고 재료 개수 Count 를 변환
* 
*/
   function filterIngredients() {
       const keyword = normalize($('input[id="ingredientSearch"]').val());  // 재료 검색어
       let count = 0;  
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {
           const $button = $(this);
		   const target = normalize($button.attr('data-ingredient-name') + ' ' + $button.attr('data-ingredient-alias'));
		   const visible = target.includes(keyword);
            
           $button.prop('hidden', !visible); 
		   
           if (visible) count++; 
       }); 
       $('span[id="ingredientResultCount"]').text(count + '개');
   }
   
/**
* 재료 추가 버튼 즉, 재료 div 태그를 클릭하면 span 태그와 삭제 버튼을 만들어주는 함수
* 
*/
   function renderSelected() {
       const values = Array.from(selected.values());   
  
       
       $('span[id="selectedCount"]').text(values.length);  
       const $list = $('div[id="selectedList"]').empty();  
       
       if (values.length === 0) {
            $('<span class="text-secondary small py-2" id="selectedEmpty"></span>')
               .text('선택한 재료가 여기에 표시돼요.').appendTo($list);
       }
       
       $.each(values, function (_, item) {
       	const $chip = $('<span class="selected-chip"></span>');
           $('<span class="emoji"></span>').text(item.emoji).appendTo($chip); 
           $('<span></span>').text(item.name).appendTo($chip); 
           
           // 삭제 버튼 생성
           $('<button type="button" class="remove-chip">×</button>')
               .attr('data-remove', item.key)
               .attr('aria-label', item.name + ' 삭제').appendTo($chip); 
			              
           $list.append($chip); 
		   
       });// end of $.each(values, function (_, item) {})----------------------
       
       
       $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {	
           const $button = $(this);
           const active = selected.has(normalize($button.attr('data-ingredient-name')));

           $button.toggleClass('selected', active).attr('aria-pressed', String(active));
 
       });// end of $('div[id="ingredientGrid"] button[data-ingredient-name]').each(function () {})-------------
       
       
   }// end of function renderSelected()-------------------------------------------------------


/**
 * 사용자의 재로 저장 공간인 selected에 존재한다면 삭제,
 * 존재하지 않는다면 추가
 * 
 * @param {string} name - 재료 이름
 * @param {string} emoji - 이모티콘 
 */
   function toggleIngredient(name, emoji) {
       const key = normalize(name); 
       if (selected.has(key)) {  
       	selected.delete(key); 
       }
       else {
       	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: emoji || guessEmoji(name) 
       		              });
            }
       
       renderSelected();
       
   }// end of function toggleIngredient(name, emoji)---------------------------
   
   

   /**
	* 사용자가 입력한 재료를 selected에 추가, 이미 선택된 재료면 중복 추가 안 함
	* key == name 임
    */
    function addCustomIngredient() {
       const $input = $('input[id="ingredientSearch"]');  
       const name = String($input.val()).trim();  
       
       if (!name) {  
        	$input.val('').trigger('focus');
			
       	return; 
       }
	   
	   // 재료는 영어, 숫자 등으로 이루어진 문자열 불가능
	   // 오직 한국어로만 가능함
	   if (!/^[가-힣\s]+$/.test(name)) {
	       alert('재료는 완성된 한글로만 입력해 주세요.');
	       $input.trigger('focus');
	       return;
	   }
       
       const key = normalize(name); 
       
       if (!selected.has(key)) {
        	selected.set(key, { key: key, 
       		                name: name, 
       		                emoji: guessEmoji(name) });
       }
       
       $input.val(''); 
	   filterIngredients();
	   
       
       renderSelected(); 
      
       
   }// end of function addCustomIngredient()-----------------------------------
   
   
   
   function hideBrokenImages($container) {
       $container.find('img.recipe-image, img.manual-image').on('error', function () {
           $(this).hide();
       });
   }

   

/**
 * 추천 레시피가 없을 경우 사용자에게 보여지는 텍스트
 * 
 * @param {string} title - 타이틀 상단(ex.존재하지 않습니다.)
 * @param {string} description - 구체적인 내용 
 */
   function emptyState(title, description) {
       return `<div class="col-12">
                  <div class="empty-state">
                     <div class="empty-icon">🍲</div>
                     <h3 class="h6 fw-bold text-dark">${escapeHtml(title)}</h3>
                     <p class="small mb-0">${escapeHtml(description)}</p>
                  </div>
               </div>`;
   }


	/**
	 * 재료 추천하기를 눌렀을 때 서버에 요청을 보내는 함수
	 */
   function recommendRecipes() {

        if (selected.size === 0) {
           alert('재료를 한 개 이상 선택해 주세요.');
           return;
       }

     
       const question = String($('input[id="recipeSearchInput"]').val() ?? '').trim();

       
       const $button = $('button[id="recipeSearchButton"]');  
       const $results = $('div[id="recipeResults"]'); 
       const $label = $('p[id="resultsLabel"]');  
       const $count = $('div.result-count');  

       
	   const requestData = {
	       ingredients: Array.from(selected.values()).map(function (item) {
	           return item.name;
	       }),
	       
	       question: question
	   };
              

       $button.prop('disabled', true).text('추천 중...');

       

       $results.html(`<div class="col-12">
                        <div class="empty-state">
		                <div class="spinner-border text-success" role="status" aria-label="로딩 중"></div>
		                <p class="text-secondary mt-3 mb-0">재료에 맞는 레시피를 찾고 있습니다.</p>
		             </div>
		           </div>`);

       $label.text('추천 결과 조회 중...'); 
       
       $count.text('');

       
       $.ajax({
           url: API.recommend, 
           type: 'POST',
           contentType: 'application/json; charset=UTF-8',
           data: JSON.stringify(requestData),
           dataType: 'json',
           
        // ▣ CSRF AJAX 사용시 설정 및 실행하기
  		beforeSend: function(xhr) {  
			xhr.setRequestHeader(header, token);
			// 데이터를 전송하기 전에 헤더에 csrf값을 넣어준다.
        }, 
           

           success: function (data) {

            const recipes = data;

             if (!Array.isArray(recipes)) {
                showRecommendError('서버의 레시피 응답 형식이 올바르지 않습니다.');
                return;
            }

         
            if (recipes.length === 0) {
               
                $results.html( emptyState('추천 레시피가 없습니다.', '다른 재료를 선택하거나 질문을 바꿔 보세요.') );
                
                $label.text('재료를 선택하고 질문한 뒤 추천 버튼을 눌러보세요.');
                $count.text('추천 결과 0개');
                return;
            }

           
            try {
                renderRecipes(recipes);

                $label.text(question
                    ? '"' + question + '" 질문과 선택한 재료를 기준으로 AI가 추천한 결과입니다.'
                    : '선택한 재료를 기준으로 AI가 추천한 결과입니다.');
                $count.text('추천 결과 ' + recipes.length + '개');

            } catch (error) {
                console.error('레시피 출력 오류:', error);
                showRecommendError(error.message);
            }
           },


           error: function (xhr, textStatus, errorThrown) {

               console.error('레시피 추천 오류:', xhr);

               const message = xhr.responseJSON?.message
                   || errorThrown
                   || textStatus
                   || '서버 요청 중 오류가 발생했습니다.';
 
               showRecommendError(message);
           },

           
           complete: function () {

			   $button.prop('disabled', false).text('레시피 추천받기');
           }
       });

       
       function showRecommendError(message) {

           $results.html(`<div class="col-12"><div class="alert alert-danger">
               <strong>레시피 추천에 실패했습니다.</strong>
               <p class="small mb-2 mt-2">${escapeHtml(String(message))}</p>
               </div></div>`);

           $label.text('추천 결과 조회 실패');
           $count.text('');
       }
       
   }// end of function recommendRecipes()------------------------------------------
   
   
/**
 * 배열을 문자열로 바꿔주는 함수
 */
   function formatIngredients(value) {
       return Array.isArray(value) ? value.join(', ') : '';
   }
   

   /**
	* 추천받은 레시피를 렌더링
	* 
	* @param {Array} recipes - 서버로부터 전달받은 레시피 배열 
    */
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
				   ${id ? `<a href="${escapeHtml(API.detail(id))}"
				   class="btn btn-outline-success btn-sm">해당 레시피로 이동하기</a>` : ''}
               </div></div></div></article></div>`;
           $results.append(card);
       });

       hideBrokenImages($results);
       
   }// end of function renderRecipes(recipes) {}---------------------------------------
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
     