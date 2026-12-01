// ▣ CSRF AJAX 사용시 설정 및 실행하기 
// templates/layout/layout_main.html 파일의 meta 태그 안에있는 content를 가져와서 AJAX  beforeSend(데이터를 전송하기전) 에 HTTP Header 를 SET 해야 한다.
const token = $("meta[name='_csrf']").attr("content");
const header = $("meta[name='_csrf_header']").attr("content");
 
const selected = new Map(); 

const ICON_BASE = '/hansikmatzip/imges/jungyj/ingredients/';  


function createIcon(icon) {
    const $img = $('<img class="ingredient-img" alt="" loading="lazy">')
                 .attr('src', ICON_BASE + icon + '.svg');
    $img.on('error', function () { $(this).hide(); });  // 이미지 오류 이벤트는 위임이 안 되므로 직접 바인딩
    return $img;
}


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
    { name:'키위',     aliases:[],            icon:'🥝' }
];
   


const iconLookup = [];
ingredients.forEach(function (item) {
    [item.name].concat(item.aliases).forEach(function (word) {
        iconLookup.push({ word: word, icon: item.icon });
    });
});
iconLookup.sort(function (a, b) { return b.word.length - a.word.length; });
	 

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
	    event.preventDefault();             // 이건 왜 들어가 있을까
		recommendRecipes();
	});

	// 다시시도 버튼인데 이거 그냥 삭제해도 될듯
	$('div[id="recipeResults"]').on('click', '#retryRecommendBtn', recommendRecipes);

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

// normalize 는 모든 공백 제거 --> 이거 사용자 정의 함수임 js에서 제공해주는 함수는 아님
// 검색어를 입력했을 때 존재하면 해당 재료 버튼 보여주고 재료 개수 count 변화주는 코드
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
   
// 재료 추가 버튼 즉 재료 div 를 클릭하면 span 태그와 삭제 버튼 만들어주는 함수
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

// 재료명을 key 로 사용함 
// 만약 사용자의 재료 저장 공간인 selected에 존재한다면 삭제 존재하지 않는다면 추가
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
   
   
   // 객체 배열에 존재하지 않는 것에 대해서 key 하고 name 줘서 selected에 저장함
   // 이거 나중에 비속어나 이런거 처리할 수 있도록 따로 함수 만들어야 할지도 모르겠음
    function addCustomIngredient() {
       const $input = $('input[id="ingredientSearch"]');  
       const name = String($input.val()).trim();  
       
       if (!name) {  
        	$input.val('').trigger('focus');
			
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

   
// 이거 삭제하면서 없어진 ajax 요청인듯 함 다시 보고 필요한지 확인
function requestJson(url) {
    return $.ajax({
        url: url,
        method: 'GET',
        dataType: 'json'
    }).catch(function(xhr) {
        throw new Error(xhr.responseJSON?.message || '서버 요청 실패: HTTP ' + xhr.status);
    });
}

// 추천 레시피가 없을 경우 사용자에게 보여지는 텍스트
   function emptyState(title, description) {
       return `<div class="col-12">
                  <div class="empty-state">
                     <div class="empty-icon">🍲</div>
                     <h3 class="h6 fw-bold text-dark">${escapeHtml(title)}</h3>
                     <p class="small mb-0">${escapeHtml(description)}</p>
                  </div>
               </div>`;
   }


   // 서버에 요청 보내는 함수
   // 이제 유효성 검사도 같이 들어감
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
  		/* beforeSend: function(xhr) {  
			xhr.setRequestHeader(header, token);
			// 데이터를 전송하기 전에 헤더에 csrf값을 넣어준다.
        }, */
           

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
               <button type="button" class="btn btn-outline-danger btn-sm"
                       id="retryRecommendBtn">다시 시도</button>
               </div></div>`);

           $label.text('추천 결과 조회 실패');
           $count.text('');
       }
       
   }// end of function recommendRecipes()------------------------------------------
   
   
// 배열을 문자열로 바꿔주는 함수(?) 
   function formatIngredients(value) {
       return Array.isArray(value) ? value.join(', ') : '';
   }
   

   // 추천 받은 레시피 그려주는 함수   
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
     