package lychee.hotel.controller;

import lychee.hotel.pojo.HotelDocPageResult;
import lychee.hotel.pojo.PageQueryDTO;
import lychee.hotel.service.impl.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hotel")
public class HotelController {
    @Autowired
    private HotelService hotelService;
    @PostMapping("/list")
    public HotelDocPageResult list(@RequestBody PageQueryDTO pageQueryDTO) {
        return hotelService.search(pageQueryDTO);
    }
}
