package com.krushnabajaj.tubefetch.review;

/** One line of the checklist: what was measured, the verdict, and what to do about it. */
public record Check(String name, String value, Verdict verdict, String advice) {

	public enum Verdict {
		GOOD, WARN, BAD;

		public String label() {
			return switch (this) {
				case GOOD -> "Good";
				case WARN -> "Could improve";
				case BAD -> "Fix this";
			};
		}
	}
}
