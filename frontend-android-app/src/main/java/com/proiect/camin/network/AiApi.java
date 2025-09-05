package com.proiect.camin.network;

import com.proiect.camin.model.dto.AiBatchDto;
import com.proiect.camin.model.dto.AiBatchCreateDto;
import com.proiect.camin.model.dto.ProposalDto;
import com.proiect.camin.model.dto.PageResponse;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;

public interface AiApi {
    
    @POST("api/v1/ai/batches")
    Call<AiBatchDto> createBatch(@Body AiBatchCreateDto batchCreate);
    
    @GET("api/v1/ai/batches")
    Call<PageResponse<AiBatchDto>> getBatches(@Query("page") int page, @Query("size") int size);
    
    @GET("api/v1/ai/batches/{id}")
    Call<AiBatchDto> getBatch(@Path("id") Long id);
    
    @GET("api/v1/ai/batches/{id}/proposals")
    Call<List<ProposalDto>> getBatchProposals(@Path("id") Long batchId);
    
    @POST("api/v1/ai/batches/{id}/commit")
    Call<Void> commitBatch(@Path("id") Long batchId);
}
