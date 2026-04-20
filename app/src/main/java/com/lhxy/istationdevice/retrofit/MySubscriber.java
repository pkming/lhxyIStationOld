package com.lhxy.istationdevice.retrofit;


import com.lhxy.istationdevice.retrofit.exception.ApiException;

import io.reactivex.Observer;

/**
 * --
 * Created by 李凯 on 17/4/10.
 */
public abstract class MySubscriber<T> implements Observer<T> {
	String TAG = MySubscriber.class.getName();

	@Override
	public void onError(Throwable e) {
		if(e instanceof ApiException){
			onError((ApiException)e);
		}else{
			onError(new ApiException(e,123));
		}
	}

	public abstract void onError(ApiException ex);



}
