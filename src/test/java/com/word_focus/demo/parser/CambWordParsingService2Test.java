//package com.word_focus.demo.parser;
//
//import com.word_focus.demo.entity.cambrige.CambWordEntity;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.io.File;
//import java.io.IOException;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//
//@SpringBootTest
//class CambWordParsingService2Test {
//
//    @InjectMocks
//    private CambWordParsingService2 wordParsingService;
//
//    @Test
//    void testBuildWordEntity_withValidSampleHTML_shouldReturnParsedWordEntity() throws IOException {
//        // Arrange: Load sample HTML file from resources
//        File sampleHtmlFile = new File("src/test/resources/sample-run-v2.html");
//        Document document = Jsoup.parse(sampleHtmlFile, "UTF-8");
//        String wordText = "run";
//
//        // Act
//        CambWordEntity result = wordParsingService.buildWordEntity(document, wordText);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(wordText, result.getWord());
//
//        // Verify inflections
//        assertEquals("running", result.getPresentParticiple());
//        assertEquals("ran", result.getPastTense());
//        assertEquals("run", result.getPastParticiple());
//
//        // Verify definitions
//        assertNotNull(result.getDefinitions());
//        assertEquals(22, result.getDefinitions().size()); // Assuming the sample file has 1 definition
//
//    }
//
//}