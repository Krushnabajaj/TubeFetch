package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChannelRefParserTest {

	@ParameterizedTest
	@CsvSource({
		"@mkbhd, HANDLE, @mkbhd",
		"https://www.youtube.com/@mkbhd, HANDLE, @mkbhd",
		"youtube.com/@mkbhd/videos, HANDLE, @mkbhd",
		"m.youtube.com/@Fireship, HANDLE, @Fireship",
		"UCBJycsmduvYEL83R_U4JriQ, ID, UCBJycsmduvYEL83R_U4JriQ",
		"https://www.youtube.com/channel/UCBJycsmduvYEL83R_U4JriQ, ID, UCBJycsmduvYEL83R_U4JriQ",
		"youtube.com/c/veritasium, HANDLE, @veritasium",
		"https://www.youtube.com/user/marquesbrownlee, USERNAME, marquesbrownlee",
	})
	void findsTheChannel(String input, ChannelRef.Kind kind, String value) {
		assertThat(ChannelRefParser.parse(input)).contains(new ChannelRef(kind, value));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "mkbhd", "@a", "https://youtu.be/dQw4w9WgXcQ", "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
			"https://example.com/@mkbhd", "youtube.com/channel/not-an-id", "#cricket" })
	void rejectsWhatIsNotAChannel(String input) {
		assertThat(ChannelRefParser.parse(input)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "@MKBHD", "@mkbhd" })
	void handlesShareACacheKeyWhateverTheCase(String input) {
		assertThat(ChannelRefParser.parse(input).orElseThrow().key()).isEqualTo("HANDLE:@mkbhd");
	}
}
