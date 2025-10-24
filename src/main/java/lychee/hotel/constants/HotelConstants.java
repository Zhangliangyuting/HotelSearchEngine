package lychee.hotel.constants;

public class HotelConstants {

    public static final String MAPPING_TEMPLATE = "{\n" +
            "  \"mappings\": {\n" +                       // ➕ 额外多加的一层
            "    \"mappings\": {\n" +
            "      \"properties\": {\n" +
            "        \"all\":      { \"type\": \"text\", \"analyzer\": \"ik_max_word\" },\n" +
            "        \"score\":    { \"type\": \"integer\" },\n" +
            "        \"address\":  { \"type\": \"keyword\", \"index\": false },\n" +
            "        \"business\": { \"type\": \"keyword\" },\n" +
            "        \"city\":     { \"type\": \"keyword\", \"copy_to\": \"all\" },\n" +
            "        \"price\":    { \"type\": \"integer\" },\n" +
            "        \"starName\": { \"type\": \"keyword\" },\n" +
            "        \"name\":     { \"type\": \"text\", \"analyzer\": \"ik_max_word\", \"copy_to\": \"all\" },\n" +
            "        \"location\": { \"type\": \"geo_point\" },\n" +
            "        \"id\":       { \"type\": \"keyword\" },\n" +
            "        \"pic\":      { \"type\": \"keyword\", \"index\": false },\n" +
            "        \"brand\":    { \"type\": \"keyword\", \"copy_to\": \"all\" }\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "}";
}
