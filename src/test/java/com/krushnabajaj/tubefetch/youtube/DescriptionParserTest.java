package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.youtube.DescriptionParser.Chapter;
import com.krushnabajaj.tubefetch.youtube.DescriptionParser.Link;

class DescriptionParserTest {

	@Test
	void readsChaptersInTheFormsCreatorsWrite() {
		String d = "Intro text\n00:00 Intro\n1:20 - Setup\n(5:45) Controllers\n1:02:03 | Wrap up\nnot a chapter 9:99";
		assertThat(DescriptionParser.chapters(d)).extracting(Chapter::seconds, Chapter::title)
			.containsExactly(
					org.assertj.core.groups.Tuple.tuple(0, "Intro"),
					org.assertj.core.groups.Tuple.tuple(80, "Setup"),
					org.assertj.core.groups.Tuple.tuple(345, "Controllers"),
					org.assertj.core.groups.Tuple.tuple(3723, "Wrap up"));
	}

	@Test
	void followsYouTubesRulesForChapters() {
		assertThat(DescriptionParser.chapters("1:00 Not from zero\n2:00 Second\n3:00 Third")).isEmpty();
		assertThat(DescriptionParser.chapters("0:00 Only\n1:00 Two")).isEmpty();
		assertThat(DescriptionParser.chapters("0:00 A\n2:00 B\n1:00 Back in time\n3:00 C")).hasSize(3);
		assertThat(DescriptionParser.chapters(null)).isEmpty();
	}

	@Test
	void listsEachLinkOnceWithoutTrailingPunctuation() {
		String d = "Code: https://github.com/me/repo. Docs (https://www.spring.io/guides), again https://github.com/me/repo";
		assertThat(DescriptionParser.links(d)).extracting(Link::url, Link::host)
			.containsExactly(
					org.assertj.core.groups.Tuple.tuple("https://github.com/me/repo", "github.com"),
					org.assertj.core.groups.Tuple.tuple("https://www.spring.io/guides", "spring.io"));
		assertThat(DescriptionParser.links("no links here")).isEmpty();
	}
}
