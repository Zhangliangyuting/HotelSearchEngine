package lychee.hotel.service;

import lychee.hotel.pojo.Hotel;
import com.baomidou.mybatisplus.extension.service.IService;
import lychee.hotel.pojo.HotelDocPageResult;
import lychee.hotel.pojo.PageQueryDTO;

public interface IHotelService extends IService<Hotel> {
    HotelDocPageResult search(PageQueryDTO pageQueryDTO);
}
