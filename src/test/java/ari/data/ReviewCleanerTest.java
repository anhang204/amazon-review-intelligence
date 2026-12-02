package ari.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReviewCleanerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static ObjectNode rec(String json) throws Exception {
        return (ObjectNode) MAPPER.readTree(json);
    }

    private static final String OK = "{\"rating\": 5.0, \"title\": \"T\", \"text\": \"x\", \"user_id\": \"U\","
            + " \"parent_asin\": \"P\", \"timestamp\": 1500000000000, \"verified_purchase\": true}";

    @Test
    void reviewTextRemovesBrDecodesEntitiesAndCollapsesSpace() {
        assertEquals("Great game Loved it",
                ReviewCleaner.reviewText("  Great  game ", "<br />Loved<BR>it\n"));
        assertEquals("He said \"wow\" & left <3 'ok'",
                ReviewCleaner.reviewText("He said &#34;wow&quot;", "&amp; left &lt;3 &#x27;ok&#39;"));
        assertEquals("café &unknown;", ReviewCleaner.reviewText("caf&#233;", "&unknown;"));
        assertEquals("a b", ReviewCleaner.reviewText("a \u0001", "\tb"));
        assertEquals("", ReviewCleaner.reviewText(" ", "<br/><br />&nbsp;"));
    }

    @Test
    void tokenCountMatchesWhitespaceSplit() {
        assertEquals(0, ReviewCleaner.tokenCount(""));
        assertEquals(1, ReviewCleaner.tokenCount("one"));
        assertEquals(3, ReviewCleaner.tokenCount(ReviewCleaner.reviewText(" a  b ", "c ")));
    }

    @Test
    void dropReasonsAreCountedInOrder() throws Exception {
        ReviewCleaner c = new ReviewCleaner();
        assertNotNull(c.clean(rec(OK)));
        assertNull(c.clean(rec(OK)));                                                   // trùng khóa
        assertNull(c.clean(rec(OK.replace("5.0", "0.5"))));                             // rating ngoài [1,5]
        assertNull(c.clean(rec(OK.replace("\"U\"", "\"  \""))));                        // user_id rỗng
        assertNull(c.clean(rec(OK.replace("true", "\"yes\""))));                        // verified sai kiểu
        assertNull(c.clean(rec(OK.replace("1500000000000", "631152000000"))));          // năm 1990
        assertNull(c.clean(rec(OK.replace("\"T\"", "\"\"").replace("\"x\"", "\"<br />\""))));   // text rỗng
        // Text rỗng nhưng cùng khóa: tính là EMPTY_TEXT, không phải DUPLICATE (luật đầu tiên vi phạm)
        assertEquals(1, c.dropped(ReviewCleaner.Drop.DUPLICATE));
        assertEquals(3, c.dropped(ReviewCleaner.Drop.INVALID_FIELD));
        assertEquals(1, c.dropped(ReviewCleaner.Drop.TIMESTAMP_OUT_OF_RANGE));
        assertEquals(1, c.dropped(ReviewCleaner.Drop.EMPTY_TEXT));
        assertEquals(1, c.kept());
    }

    @Test
    void timestampBoundsAreHalfOpen() throws Exception {
        ReviewCleaner c = new ReviewCleaner();
        assertNotNull(c.clean(rec(OK.replace("1500000000000", "820454400000"))));      // 1996-01-01 giữ
        assertNull(c.clean(rec(OK.replace("1500000000000", "1704067200000"))));        // 2024-01-01 loại
    }

    @Test
    void platformMappingFollowsProposal() throws Exception {
        assertEquals("PlayStation", PlatformMapper.groupOf(MAPPER.readTree("[\"Video Games\", \"PlayStation 5\"]")));
        assertEquals("Xbox", PlatformMapper.groupOf(MAPPER.readTree("[\"Video Games\", \"Xbox Series X & S\"]")));
        assertEquals("PC", PlatformMapper.groupOf(MAPPER.readTree("[\"Video Games\", \"Mac\"]")));
        assertEquals("Legacy", PlatformMapper.groupOf(
                MAPPER.readTree("[\"Video Games\", \"Legacy Systems\", \"PlayStation Systems\"]")));
        assertEquals("Other", PlatformMapper.groupOf(MAPPER.readTree("[]")));
        assertEquals("Other", PlatformMapper.groupOf(MAPPER.readTree("[\"Video Games\"]")));
        assertEquals("Other", PlatformMapper.groupOf(null));
        assertEquals("Other", PlatformMapper.groupOf(MAPPER.readTree("[\"Video Games\", \"Game Genre of the Month\"]")));
    }
}
