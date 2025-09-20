package com.techacademy.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.techacademy.entity.User;

@SpringBootTest
@AutoConfigureMockMvc //MockMvcを自動的に使えるようにする
@ExtendWith(SpringExtension.class)//JUnit5でSpring Testを動かすための設定
class UserControllerTest {
	private MockMvc mockMvc; //mockMvcはサーバーを動かすことなくHTTｐリクエストを再現できる。コントローラーのテストで使用する
	
	private final WebApplicationContext webApplicationContext; //DIコンテナの役割を持ち、コントローラなどのBeanをここから取得
	
	UserControllerTest(WebApplicationContext context) {
        this.webApplicationContext = context; //this.webApplicationContextに保存して、後MockMvcを構築するのに使う
	}
	
	@BeforeEach //テスト実行前に毎回呼ばれる
	void beforeEach() {		
		mockMvc = MockMvcBuilders
				.webAppContextSetup(webApplicationContext) //WebApplicationContextをもとにMockMvcを構築
				.apply(springSecurity()).build(); // SpringSecurityを有効にした状態のテストが可能
	}

	@Test
	@DisplayName("User更新画面")//テストの名前
	@WithMockUser//Spring Securityでログインユーザーが必要な場合、ダミーユーザーとして認証済みの状態でテストを実行
	void testGetUser()throws Exception {
		// HTTPリクエストに対するレスポンスの検証
		MvcResult result = mockMvc.perform(get("/user/update/1/")) ///user/update/1/ にアクセスしたのと同じリクエストを送る
		        .andExpect(status().isOk()) //HTTPステータスが200 OKであることを確認
		        .andExpect(model().attributeExists("user")) //Modelに"user"という属性が存在することを確認
		        .andExpect(model().hasNoErrors()) //入力エラー（BindingResult）がないことを確認
		        .andExpect(view().name("user/update")) //表示されるView名がuser/updateであることを確認
		        .andReturn(); //実際のレスポンス内容（MvcResult）を取得
		
		//Modelの中身を検証する
		User user = (User)result.getModelAndView().getModel().get("user");//Modelから "user" を取り出す
		assertEquals(1, user.getId()); //assertEquals(期待値, 実際の値)
        assertEquals("キラメキ太郎", user.getName());//id=1、name="キラメキ太郎"であることを確認	
	}
	
    //（お題）getList()メソッドに対するテスト
	@Test
	@DisplayName("User一覧画面")
	@WithMockUser
	void testGetList()throws Exception {
		MvcResult result = mockMvc.perform(get("/user/list"))
				.andExpect(status().isOk())    //HTTPステータスが200OKであること
				.andExpect(model().attributeExists("userlist"))    //Modelにuserlistが含まれていること
				.andExpect(model().hasNoErrors())    //Modelにエラーが無いこと
				.andExpect(view().name("user/list"))    //viewの名前が user/list であること
				.andReturn();		
		
		//Modelからuserlistを取り出す
		List<User> userlist = (List<User>)result.getModelAndView().getModel().get("userlist");		
		
		//件数が3件であること
		assertEquals(3, userlist.size());
		
		//userlistから1件ずつ取り出し、idとnameを検証する
		assertEquals(1, userlist.get(0).getId());
		assertEquals("キラメキ太郎", userlist.get(0).getName());
		
		assertEquals(2, userlist.get(1).getId());
		assertEquals("キラメキ次郎", userlist.get(1).getName());
		
		assertEquals(3, userlist.get(2).getId());
		assertEquals("キラメキ花子", userlist.get(2).getName());			
		}
		
}
