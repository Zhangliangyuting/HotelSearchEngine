package lychee.hotel;

import com.alibaba.fastjson.JSON;
import lychee.hotel.pojo.Hotel;
import lychee.hotel.pojo.HotelDoc;
import lychee.hotel.service.impl.HotelService;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
class HotelDemoApplicationTests {

    @Autowired
    private HotelService hotelService;
    @Autowired
    private RestHighLevelClient client;
    @Test
    void contextLoads() {
    }

    @Test
    void testBulkRequest() {
        try {
            List<Hotel> list = hotelService.list();
            System.out.print(list.size());
            BulkRequest bulkRequest = new BulkRequest();
            for(Hotel hotel : list) {
                HotelDoc hotelDoc = new HotelDoc(hotel);
                bulkRequest.add(new IndexRequest("hotel").id(hotelDoc.getId().toString()).source(JSON.toJSONString(hotelDoc), XContentType.JSON));
            }
            client.bulk(bulkRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
