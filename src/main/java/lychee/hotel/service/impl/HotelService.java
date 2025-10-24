package lychee.hotel.service.impl;

import com.alibaba.fastjson.JSON;
import lychee.hotel.mapper.HotelMapper;
import lychee.hotel.pojo.Hotel;
import lychee.hotel.pojo.HotelDoc;
import lychee.hotel.pojo.HotelDocPageResult;
import lychee.hotel.pojo.PageQueryDTO;
import lychee.hotel.service.IHotelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.lucene.queries.function.FunctionScoreQuery;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.geo.GeoPoint;
import org.elasticsearch.common.unit.DistanceUnit;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RankFeatureQueryBuilder;
import org.elasticsearch.index.query.functionscore.FunctionScoreQueryBuilder;
import org.elasticsearch.index.query.functionscore.ScoreFunctionBuilder;
import org.elasticsearch.index.query.functionscore.ScoreFunctionBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.elasticsearch.search.sort.SortOrder.ASC;

@Service
public class HotelService extends ServiceImpl<HotelMapper, Hotel> implements IHotelService {
    @Autowired
    private RestHighLevelClient client;

    /**
     * page query
     * @param pageQueryDTO
     * @return
     */
    public HotelDocPageResult search(PageQueryDTO pageQueryDTO) {
        try {
            SearchRequest searchRequest = new SearchRequest("hotel");
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            String key = pageQueryDTO.getKey();
            if(key ==null||"".equals(key)){
                boolQuery.must(QueryBuilders.matchAllQuery());
            }
            else{
                boolQuery.must(QueryBuilders.termQuery("key",key));
            }

            if(pageQueryDTO.getCity()!=null&&!"".equals(pageQueryDTO.getCity())){
                boolQuery.must(QueryBuilders.termsQuery("city",pageQueryDTO.getCity()));
            }

            if(pageQueryDTO.getBrand()!=null&&!"".equals(pageQueryDTO.getBrand())){
                boolQuery.must(QueryBuilders.termsQuery("brand",pageQueryDTO.getBrand()));
            }

            if(pageQueryDTO.getMaxPrice()!=null){
                boolQuery.filter(QueryBuilders.rangeQuery("price").lte(pageQueryDTO.getMaxPrice()));
            }

            if(pageQueryDTO.getMinPrice()!=null){
                boolQuery.filter(QueryBuilders.rangeQuery("price").gte(pageQueryDTO.getMinPrice()));
            }
            if(pageQueryDTO.getStarName()!=null&&!"".equals(pageQueryDTO.getStarName())){
                boolQuery.must(QueryBuilders.termsQuery("starName",pageQueryDTO.getStarName()));
            }

            FunctionScoreQueryBuilder functionScoreQueryBuilder = QueryBuilders.functionScoreQuery(boolQuery,
                    new FunctionScoreQueryBuilder.FilterFunctionBuilder[]{new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                            QueryBuilders.termQuery("isAD",true),
                            ScoreFunctionBuilders.weightFactorFunction(10)
                    )});

            searchRequest.source().query(functionScoreQueryBuilder);

            //分页
            searchRequest.source().from(pageQueryDTO.getSize()*(pageQueryDTO.getPage()-1)).size(pageQueryDTO.getSize());

            String location = pageQueryDTO.getLocation();
            //排序
            if(location!=null&&!"".equals(location)){
                searchRequest.source().sort(SortBuilders.geoDistanceSort("location",new GeoPoint(location)).order(ASC).unit(DistanceUnit.KILOMETERS));

            }
            SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
            return handleResponse(response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private HotelDocPageResult handleResponse(SearchResponse response) {
        SearchHits hits = response.getHits();
        long total = hits.getTotalHits().value;
        SearchHit[] searchHits = hits.getHits();
        List<HotelDoc> hotelDocs = new ArrayList<>();
        for(SearchHit searchHit : searchHits){
            String json = searchHit.getSourceAsString();
            HotelDoc hotelDoc = JSON.parseObject(json, HotelDoc.class);

            Object[] sortValues = searchHit.getSortValues();
            if(sortValues!=null&&sortValues.length>0){
                hotelDoc.setDistance(sortValues[0]);
            }
            hotelDocs.add(hotelDoc);
        }

        return new HotelDocPageResult(total, hotelDocs);
    }
}
