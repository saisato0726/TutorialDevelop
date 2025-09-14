package com.techacademy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne; //認証で追加
import jakarta.persistence.PreRemove;//認証で追加
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email; //入力チェックで追加
import jakarta.validation.constraints.Max; //入力チェックで追加
import jakarta.validation.constraints.Min; //入力チェックで追加
import jakarta.validation.constraints.NotEmpty; //入力チェックで追加
import jakarta.validation.constraints.NotNull; //入力チェックで追加

import org.hibernate.validator.constraints.Length;//入力チェックで追加
import org.springframework.transaction.annotation.Transactional; //認証で追加

import lombok.Data;

@Data
@Entity
@Table(name = "user")
public class User {

    /** 性別用の列挙型 */
    public static enum Gender {
        男性, 女性
    }

    /** 主キー。自動生成 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 名前。20桁。null不許可 */
    @Column(length = 20, nullable = false)
    @NotEmpty //入力チェックで追加
    @Length(max=20) //入力チェックで追加
    private String name;

    /** 性別。2桁。列挙型（文字列） */
    @Column(length = 2)
    @Enumerated(EnumType.STRING)
    @NotNull //入力チェックで追加
    private Gender gender;

    /** 年齢 */
    @Min(0) //入力チェックで追加
    @Max(120) //入力チェックで追加
    private Integer age;

    /** メールアドレス。50桁。null許可 */
    @Column(length = 50)
    @Email //入力チェックで追加
    @Length(max=50) //入力チェックで追加
    private String email;
    
    //認証で追加ここから
    @OneToOne(mappedBy="user")
    private Authentication authentication;
    
    /** レコードが削除される前に行なう処理 */
    @PreRemove
    @Transactional
    private void preRemove() {
    	// 認証エンティティからuserを切り離す
    	if(authentication!= null){
    		authentication.setUser(null);
    	}
    }

}