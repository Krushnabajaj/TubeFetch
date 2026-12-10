package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HashtagsTest {

	@Test
	void normalizesWhatPeopleType() {
		assertThat(Hashtags.normalize("#Cricket")).contains("cricket");
		assertThat(Hashtags.normalize("  study_with_me ")).contains("study_with_me");
		assertThat(Hashtags.normalize("#क्रिकेट")).isPresent();
		assertThat(Hashtags.normalize("two words")).isEmpty();
		assertThat(Hashtags.normalize("#")).isEmpty();
		assertThat(Hashtags.normalize(null)).isEmpty();
	}

	@Test
	void findsEachHashtagOnceAndSkipsLinksAndEntities() {
		assertThat(Hashtags.in("Final over! #Cricket #IPL2026 and again #cricket. See https://x.com/a#b or &#39;"))
			.containsExactly("cricket", "ipl2026");
	}
}
