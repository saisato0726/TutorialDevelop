package com.techacademy.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.techacademy.entity.Authentication;
import com.techacademy.repository.AuthenticationRepository;

@Service
public class UserDetailService implements UserDetailsService { //認証処理に使用するユーザ情報を作成
	private final AuthenticationRepository authenticationRepository;
	
	public UserDetailService(AuthenticationRepository repository) {
		this.authenticationRepository = repository;
	}
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
		//loadUserByUsername メソッドで、username をキーに AuthenticationRepository リポジトリから認証エンティティを検索
		Optional<Authentication>authentication = authenticationRepository.findById(username);
		
		if(!authentication.isPresent()) {
			//対象の認証エンティティが存在しない場合はUsernameNotFoundException をthrowします
			throw new UsernameNotFoundException("Exception:Username Not Found");
		}
		return new UserDetail(authentication.get().getUser());
		//存在する場合は、認証エンティティに含まれるUserエンティティをもとに、UserDetailオブジェクトを作成して（Spring Securityに）返します
	}

}
