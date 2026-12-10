package com.krushnabajaj.tubefetch.review;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.krushnabajaj.tubefetch.review.Check.Verdict;
import com.krushnabajaj.tubefetch.youtube.Video;

/**
 * Reviews a video's title, tags, description, hashtags, captions and likes
 * against YouTube's published limits and common creator guidance.
 */
@Component
public class VideoChecklist {

	static final int TITLE_SHOWN_IN_SEARCH = 70;
	static final int TITLE_MAX = 100;
	static final int TAG_LIMIT = 500;
	static final int DESCRIPTION_GOOD = 250;
	static final int HASHTAG_LIMIT = 60;

	private static final Pattern HASHTAG = Pattern.compile("(?<![\\w&])#([\\p{L}\\p{N}_]+)");

	public List<Check> review(Video video) {
		List<Check> checks = new ArrayList<>();
		checks.add(title(video.title()));
		checks.add(tags(video));
		checks.add(description(video.description()));
		checks.add(hashtags(video));
		checks.add(captions(video.captions()));
		Check likes = likeRate(video);
		if (likes != null) checks.add(likes);
		return checks;
	}

	Check title(String title) {
		int n = title == null ? 0 : title.codePointCount(0, title.length());
		String value = n + " of " + TITLE_MAX + " characters";
		if (n == 0) return new Check("Title", value, Verdict.BAD, "The video has no title.");
		if (n > TITLE_SHOWN_IN_SEARCH) {
			return new Check("Title", value, Verdict.WARN,
					"Search results cut titles off after about " + TITLE_SHOWN_IN_SEARCH + " characters. Put the key words first.");
		}
		if (n < 20) {
			return new Check("Title", value, Verdict.WARN, "Short titles leave out words people search for.");
		}
		return new Check("Title", value, Verdict.GOOD, "Fits in search results without being cut off.");
	}

	Check tags(Video video) {
		int count = video.tags().size();
		int used = video.tagCharacters();
		String value = count == 0 ? "No tags" : count + (count == 1 ? " tag" : " tags") + ", " + used + " of " + TAG_LIMIT + " characters";
		if (count == 0) {
			return new Check("Tags", value, Verdict.WARN,
					"Tags matter less than the title and description, but help YouTube with misspellings and related topics.");
		}
		return new Check("Tags", value, Verdict.GOOD, "Uses tags within YouTube's 500-character limit.");
	}

	Check description(String description) {
		int n = description.codePointCount(0, description.length());
		String value = String.format(Locale.ENGLISH, "%,d characters", n);
		if (n == 0) return new Check("Description", value, Verdict.BAD, "An empty description gives YouTube nothing to rank the video on.");
		if (n < DESCRIPTION_GOOD) {
			return new Check("Description", value, Verdict.WARN,
					"Short descriptions give search little to work with. Aim for a few sentences; the first 150 characters show in search.");
		}
		return new Check("Description", value, Verdict.GOOD, "Long enough for search. The first 150 characters show in results.");
	}

	Check hashtags(Video video) {
		int count = countHashtags(video.title() + "\n" + video.description());
		String value = count == 0 ? "None" : String.valueOf(count);
		if (count > HASHTAG_LIMIT) {
			return new Check("Hashtags", value, Verdict.BAD, "YouTube ignores every hashtag when a video has more than 60.");
		}
		if (count == 0) {
			return new Check("Hashtags", value, Verdict.WARN, "Up to 3 hashtags from the description appear above the title.");
		}
		return new Check("Hashtags", value, Verdict.GOOD, "The first 3 appear above the title.");
	}

	Check captions(boolean captions) {
		return captions
				? new Check("Captions", "Uploaded", Verdict.GOOD, "Uploaded captions make the video accessible and searchable.")
				: new Check("Captions", "Auto only", Verdict.WARN, "No uploaded captions. They are more accurate than automatic ones and help people watching without sound.");
	}

	Check likeRate(Video video) {
		if (video.likes() == null || video.views() == null || video.views() == 0) return null;
		double rate = 100.0 * video.likes() / video.views();
		String value = String.format(Locale.ENGLISH, "%.1f%% of viewers liked it", rate);
		return rate >= 2
				? new Check("Likes", value, Verdict.GOOD, "A healthy share of viewers pressed like.")
				: new Check("Likes", value, Verdict.WARN, "Under 2% of viewers liked it. Asking viewers directly can help.");
	}

	static int countHashtags(String text) {
		Matcher m = HASHTAG.matcher(text);
		java.util.Set<String> seen = new java.util.HashSet<>();
		while (m.find()) seen.add(m.group(1).toLowerCase(Locale.ROOT));
		return seen.size();
	}
}
