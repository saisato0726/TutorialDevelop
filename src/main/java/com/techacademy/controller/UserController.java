package com.techacademy.controller;

import java.util.Set; // 追加

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; //入力チェックで追加
import org.springframework.validation.annotation.Validated; //入力チェックで追加
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute; //登録機能で追加
import org.springframework.web.bind.annotation.PathVariable; //更新機能で追加
import org.springframework.web.bind.annotation.PostMapping; //登録機能で追加
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;//削除機能で追加

import com.techacademy.entity.User; // 追加
import com.techacademy.service.UserService;

@Controller
@RequestMapping("/user")
public class UserController {
	private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }
    
    /** 一覧画面を表示 */
    @GetMapping("/list")
    public String getList(Model model) {
    	// 全件検索結果をModelに登録
    	model.addAttribute("userlist", service.getUserList());
    	// user/list.htmlに画面遷移
    	return "user/list";
    }
    
    /** User登録画面を表示 */
    @GetMapping("/register")
    public String getRegister(@ModelAttribute User user) { //自動的に（テンプレートにデータを受け渡す）Modelにインスタンスが登録される
        // User登録画面に遷移
        return "user/register";
    }

    /** User登録処理 */
    @PostMapping("/register")
    public String postRegister(@Validated User user, BindingResult res, Model model) { 
    	//htmlのuserに値が入ると@Validated を付けることで入力チェック（バリデーション）する
    	//BindingResultはバリデーション結果を格納するオブジェクトでres.hasErrors()を呼ぶと「入力チェックでエラーがあったか？」を判定
    	if(res.hasErrors()) {
    		//エラーあり
    		return getRegister(user); //エラーの場合getRegister()メソッドを呼び出して、User登録画面を表示
    	}
        // エラーないならUser登録
        service.saveUser(user);//引数にエンティティを指定することで、HTMLのFormの項目値が、引数のuserの属性としてセットされた状態で受け取ることができ
        // 一覧画面にリダイレクトする
        return "redirect:/user/list";
    }
    
    /** User更新画面を表示 */
    //(お題）User一覧画面のリンクから遷移した場合と、postUser()メソッドから遷移した場合とで処理を分岐する
    @GetMapping("/update/{id}/")
    public String getUser(@PathVariable("id")Integer id, Model model, User user) { //{id}呼び出し
    	if(id != null) { //(お題）idで切り分ける
    	    //User一覧画面から遷移してきたら（エラーの場合でなければ）、サービス（DB）から取得したuser をセットする
    	    model.addAttribute("user", service.getUser(id));
    	} else {
    		// エラーでpostUser()から遷移してきたら、入力されたuserをそのままセットする
    		model.addAttribute("user", user);
    	}    	
    	// User更新画面に遷移
    	return "user/update";
    }
    
    /** User更新処理 */
    @PostMapping("/update/{id}/")
    public String postUser(@Validated User user, BindingResult res, Model model) { //入力チェック
    	if(res.hasErrors()) {
    		//(お題）エラーがある場合getUser()メソッドを呼び出す。その際引数のidにnullを設定
    		return getUser(null, model, user);
    	}
    	//エラーないならUser更新・登録
    	service.saveUser(user);
    	//一覧画面にリダイレクト
    	return "redirect:/user/list";
    }
    
    /** User削除処理 */
    @PostMapping(path="list", params="deleteRun")
    public String deleteRun(@RequestParam(name="idck")Set<Integer> idck, Model model) {
    	// Userを一括削除
    	service.deleteUser(idck);
    	// 一覧画面にリダイレクト
    	return "redirect:/user/list";
    }   

}
