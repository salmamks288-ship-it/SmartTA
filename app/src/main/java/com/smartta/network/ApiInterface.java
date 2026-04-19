package com.smartta.network;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiInterface {

    @POST("generate-quiz")
    Call<ResponseBody> generateQuiz(@Body Map<String, String> request);

    @POST("generate-summary")
    Call<ResponseBody> generateSummary(@Body Map<String, String> request);

    @POST("transcribe")
    Call<ResponseBody> transcribeAudio(@Body Map<String, String> request);
}