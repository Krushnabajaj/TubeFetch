package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class VideoIdParserTest {

	@ParameterizedTest
	@ValueSource(strings = {
			"https://www.youtube.com/watch?v=abcDEF12345",
			"https://youtube.com/watch?v=abcDEF12345&t=42s",
			"https://www.youtube.com/watch?feature=share&v=abcDEF12345",
			"http://m.youtube.com/watch?v=abcDEF12345",
			"https://music.youtube.com/watch?v=abcDEF12345&list=RD",
			"youtube.com/watch?v=abcDEF12345",
			"https://youtu.be/abcDEF12345",
			"https://youtu.be/abcDEF12345?si=xyz",
			"https://www.youtube.com/shorts/abcDEF12345",
			"https://www.youtube.com/embed/abcDEF12345?autoplay=1",
			"https://www.youtube-nocookie.com/embed/abcDEF12345",
			"https://www.youtube.com/live/abcDEF12345?feature=share",
			"https://www.youtube.com/v/abcDEF12345",
			"  https://youtu.be/abcDEF12345  ",
			"abcDEF12345",
			"HTTPS://WWW.YOUTUBE.COM/watch?v=abcDEF12345" })
	void findsTheIdInEveryKindOfLink(String link) {
		assertThat(VideoIdParser.parse(link)).contains("abcDEF12345");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {
			"   ",
			"hello world",
			"https://vimeo.com/123456789",
			"https://notyoutube.com/watch?v=abcDEF12345",
			"https://www.youtube.com/watch?v=short",
			"https://www.youtube.com/watch",
			"https://www.youtube.com/@somechannel",
			"https://youtu.be/",
			"https://www.youtube.com/watch?v=abc DEF12345" })
	void rejectsAnythingWithoutAVideoId(String link) {
		assertThat(VideoIdParser.parse(link)).isEmpty();
	}
}
