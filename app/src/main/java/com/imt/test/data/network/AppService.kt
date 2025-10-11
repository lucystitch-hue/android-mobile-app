package com.imt.test.data.network

import androidx.lifecycle.LiveData
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.models.BakenImage
import com.imt.test.data.network.models.BaseResponse
import com.imt.test.data.network.models.BettingTicket
import com.imt.test.data.network.models.CheckOtpData
import com.imt.test.data.network.models.CheckPostalCodeResponse
import com.imt.test.data.network.models.CurrentRace
import com.imt.test.data.network.models.DeleteBettingTicket
import com.imt.test.data.network.models.Dummy
import com.imt.test.data.network.models.FavHorseModel
import com.imt.test.data.network.models.FavJockeyModel
import com.imt.test.data.network.models.FcmRequestParam
import com.imt.test.data.network.models.HorseRankingModel
import com.imt.test.data.network.models.IpatList
import com.imt.test.data.network.models.LatestEventDate
import com.imt.test.data.network.models.Notification
import com.imt.test.data.network.models.NotificationSettings
import com.imt.test.data.network.models.NumNotification
import com.imt.test.data.network.models.RegisDateModel
import com.imt.test.data.network.models.RequestEmail
import com.imt.test.data.network.models.SignUpData
import com.imt.test.data.network.models.SignUpParams
import com.imt.test.data.network.models.Topic
import com.imt.test.data.network.models.UpdateInfoParams
import com.imt.test.data.network.models.UrgentNoticeModel
import com.imt.test.data.network.models.UserInfo
import com.imt.test.data.network.models.UserInfoData
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AppService {
    @GET("v1/DummyEntity")
    fun fetchAll(): LiveData<ApiResponse<List<Dummy>>>


    @GET("v1/DummyEntity/{id}")
    fun fetchByID(@Path("id") id: Int): LiveData<ApiResponse<Dummy>>

    @GET("current/{systemdate}")
    fun fetchCurrentRaces(@Path("systemdate") systemdate: String): LiveData<ApiResponse<List<CurrentRace>>>

//    @GET("/TESTAP/AP/news/{systemdate}")
//    fun fetchNews(@Path("systemdate") systemdate: String): LiveData<ApiResponse<List<News>>>

    @GET("topics/{systemDate}")
    fun fetchTopic(@Path("systemDate") systemDate: String): LiveData<ApiResponse<List<Topic>>>

    @GET("login/{id}")
    fun getUserInfo(@Path("id") id: String): LiveData<ApiResponse<List<UserInfo>>>

    @GET("preview/{QRdata}")
    fun previewBakenImage(@Path("QRdata") qrData: String): LiveData<ApiResponse<BakenImage>>

    @GET("regist/{userID}/{QRdata}")
    fun registBakenImage(
        @Path("userID") userId: String,
        @Path("QRdata") qrData: String
    ): LiveData<ApiResponse<BakenImage>>

    // NOT IN USE YET
    @GET("view/{userId}/{bakenId}")
    fun getBakenImage(
        @Path("userId") userId: String,
        @Path("bakenId") bakenId: String
    ): LiveData<ApiResponse<BakenImage>>

    @GET("list/{userId}")
    fun fetchListBettingTickets(@Path("userId") userId: String): LiveData<ApiResponse<List<BettingTicket>>>

    @GET("delete/{userId}/{bakenId}")
    fun deleteBettingTicket(
        @Path("userId") userId: String,
        @Path("bakenId") bakenId: String
    ): LiveData<ApiResponse<DeleteBettingTicket>>

    @HTTP(method = "POST", path = "push-token", hasBody = true)
//    fun pushToken(@Body param: FcmRequestParam): LiveData<ApiResponse<FcmResponse>>
    fun pushToken(@Body param: FcmRequestParam): LiveData<ApiResponse<BaseResponse<Any>>>

    @HTTP(method = "DELETE", path = "drop-token", hasBody = true)
//    fun dropToken(@Body param: DropFcmRequestParam): LiveData<ApiResponse<FcmResponse>>
    fun dropToken(@Body requestBody: Map<String, String>): LiveData<ApiResponse<BaseResponse<Any>>>

    @POST("users/sign-up")
    fun signUp(@Body requestBody: SignUpParams): LiveData<ApiResponse<BaseResponse<UserInfoData>>>

    @POST("users/send-otp")
    fun sendOtp(
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<SignUpData>>>

    @POST("users/check-otp")
    fun checkOtpNewUser(@Body requestBody: Map<String, String?>): LiveData<ApiResponse<BaseResponse<CheckOtpData>>>

    @POST("users/check-otp")
    fun checkOtp(
        @Body requestBody: Map<String, String?>
    ): LiveData<ApiResponse<BaseResponse<CheckOtpData>>>

    @PATCH("users/{userId}")
    //    @PATCH("/TESTAP/AP/users/{userId}")
    fun updateUserInfo(
        @Path("userId") userId: String,
        @Body requestBody: UpdateInfoParams
    ): LiveData<ApiResponse<BaseResponse<UserInfoData>>>

    @GET("users/{userId}")
    fun fetchUserInfo(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<UserInfoData>>>

    @POST("users/{userId}/change-password")
    fun changePwd(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<Any>>>

    @DELETE("users/{userId}")
    fun deleteUser(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<Any>>>

    @POST("users/{userId}/update-password")
    fun resetPwd(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<Any>>>

    @POST("users/login")
    fun login(@Body requestBody: Map<String, String>): LiveData<ApiResponse<BaseResponse<UserInfoData>>>

    //change email
    @POST("users/{userId}/request-change-email")
    fun requestChangeEmail(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<RequestEmail>>>

    @POST("users/{userId}/update-email")
    fun updateEmail(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<Any>>>

    //ipat
    @GET("users/{userId}/ipat-list")
    fun getListIpat(
        @Path("userId") userId: String
    ): LiveData<ApiResponse<BaseResponse<IpatList>>>

    @POST("users/{userId}/update-ipat")
    fun updateIpat(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<IpatList>>>

    @POST("users/{userId}/notifications/update-setting")
    fun updateNotificationSettings(
        @Path("userId") userId: String, @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<Any>>>

    @GET("users/{userId}/notifications/count")
    fun getNumNotification(
        @Path("userId") userId: String
    ): LiveData<ApiResponse<BaseResponse<NumNotification>>>

    @GET("users/{userId}/notifications")
    fun fetchNotification(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<List<Notification>>>>

    @GET("users/{userId}/notifications/{messageCode}")
    fun getNotificationDetail(
        @Path("userId") userId: String,
        @Path("messageCode") messageCode: String
    ): LiveData<ApiResponse<BaseResponse<List<Notification>>>>

    @POST("users/{userId}/notifications/read")
    fun markAllNotificationAsRead(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<List<Notification>>>>

    @GET("users/{userId}/notifications/setting")
    fun getNotificationSettings(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<NotificationSettings>>>

    @GET("sysEnv")
    fun getUrgentNotice(): LiveData<ApiResponse<UrgentNoticeModel>>

    @GET("oversea/{systemDate}")
    fun getOverseaRaces(@Path("systemDate") systemDate: String): LiveData<ApiResponse<List<Topic>>>

    @POST("users/check-email")
    fun checkEmail(@Body mapOf: Map<String, String>): LiveData<ApiResponse<BaseResponse<SignUpData>>>

    @GET("/api/search?")
    fun checkPostalCode(@Query("zipcode") postalCode: String): LiveData<ApiResponse<CheckPostalCodeResponse>>

    @POST("users/{userId}/checkLogin")
    fun checkLogin(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<UserInfoData>>>

    @GET("users/{userId}/notifications/count")
    suspend fun getCountNotiService(
        @Path("userId") userId: String
    ): BaseResponse<NumNotification>

    @GET("users/{userId}/checkChangeEmail")
    fun checkChangeEmail(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<Any>>>

    @GET("users/{userId}/checkChangePass")
    fun checkChangePass(@Path("userId") userId: String): LiveData<ApiResponse<BaseResponse<Any>>>

    @GET("get_latest_event_date")
    fun getLatestEventDate(): LiveData<ApiResponse<BaseResponse<LatestEventDate>>>

    @GET("getRegistDate")
    fun getRegistDate(): LiveData<ApiResponse<BaseResponse<RegisDateModel>>>

    @POST("users/{userId}/updateUmacaFlg")
    fun updateUmacaFlag(
        @Path("userId") userId: String,
        @Body requestBody: Map<String, Int>
    ): LiveData<ApiResponse<BaseResponse<Any>>>

    @POST("users/checkLogin")
    fun checkLogin(@Body requestBody: Map<String, String>): LiveData<ApiResponse<BaseResponse<Any>>>

    @GET("multipleDelete/{userId}/{bakenIds}")
    fun deleteMultipleTickets(
        @Path("userId") userId: String,
        @Path("bakenIds") bakenIds: String
    ): LiveData<ApiResponse<List<BettingTicket>>>

    /* Horse Section*/
    @GET("listU/{userId}")
    fun getFavouriteHorseList(@Path("userId") userId: String): LiveData<ApiResponse<List<FavHorseModel>>>

    @GET("registU/{userId}/{blr}")
    fun addFavouriteHorse(@Path("userId") userId: String, @Path("blr") horseId: String): LiveData<ApiResponse<Any>>

    @GET("deleteU/{userId}/{blr}")
    fun deleteFavouriteHorse(
        @Path("userId") userId: String,
        @Path("blr") horseId: String
    ): LiveData<ApiResponse<List<FavHorseModel>>>

    @GET("deleteMultiU/{userId}/{blr}")
    fun deleteMultipleFavouriteHorses(
        @Path("userId") userId: String,
        @Path("blr") horseIds: String       // Long string, separated by "_"
    ): LiveData<ApiResponse<List<FavHorseModel>>>

    @GET("searchU/{userId}/{bna}/{opt}/{ewtkbc}/{sex}/{del}")
    fun searchHorse(
        @Path("userId") userId: String,
        @Path("bna") bna: String,
        @Path("opt") opt: String,
        @Path("ewtkbc") ewtkbc: String,
        @Path("sex") sex: String,
        @Path("del") del: String
    ): LiveData<ApiResponse<List<FavHorseModel>>>

    @GET("ranklistU")
    fun getTopTenList(): LiveData<ApiResponse<List<HorseRankingModel>>>

    @GET("ranklistWeeklyU")
    fun getTopTenListWeekly(): LiveData<ApiResponse<List<HorseRankingModel>>>

    /* Jockey Section*/
    @GET("listK/{userId}")
    fun getFavouriteJockeyList(@Path("userId") userId: String): LiveData<ApiResponse<List<FavJockeyModel>>>

    @GET("registK/{userId}/{joccode}")
    fun addFavouriteJockey(
        @Path("userId") userId: String,
        @Path("joccode") jockeyId: String
    ): LiveData<ApiResponse<Any>>

    @GET("deleteK/{userId}/{joccode}")
    fun deleteFavouriteJockey(
        @Path("userId") userId: String,
        @Path("joccode") jockeyId: String
    ): LiveData<ApiResponse<List<FavJockeyModel>>>

    @GET("deleteMultiK/{userId}/{joccode}")
    fun deleteMultipleFavouriteJockeys(
        @Path("userId") userId: String,
        @Path("joccode") jockeyIds: String       // Long string, separated by "_"
    ): LiveData<ApiResponse<List<FavJockeyModel>>>

    @GET("searchK/{userId}/{param}")
    fun searchJockey(
        @Path("userId") userId: String,
        @Path("param") param: String
    ): LiveData<ApiResponse<List<FavJockeyModel>>>

    @POST("users/latestLogin")
    fun updateLatestLoginValue(
        @Body requestBody: Map<String, String>
    ): LiveData<ApiResponse<BaseResponse<Any>>>
}