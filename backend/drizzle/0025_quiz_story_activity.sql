CREATE TABLE "quiz_activity" (
	"install_id" uuid NOT NULL,
	"day" date NOT NULL,
	"kind" text NOT NULL,
	"quiz_number" integer DEFAULT 0 NOT NULL,
	"starts" integer DEFAULT 0 NOT NULL,
	"completes" integer DEFAULT 0 NOT NULL,
	"best_score" integer,
	CONSTRAINT "quiz_activity_install_id_day_kind_quiz_number_pk" PRIMARY KEY("install_id","day","kind","quiz_number")
);
--> statement-breakpoint
CREATE TABLE "story_activity" (
	"install_id" uuid NOT NULL,
	"story_id" text NOT NULL,
	"day" date NOT NULL,
	"opens" integer DEFAULT 0 NOT NULL,
	"completes" integer DEFAULT 0 NOT NULL,
	CONSTRAINT "story_activity_install_id_story_id_day_pk" PRIMARY KEY("install_id","story_id","day")
);
--> statement-breakpoint
ALTER TABLE "quiz_activity" ADD CONSTRAINT "quiz_activity_install_id_app_installs_install_id_fk" FOREIGN KEY ("install_id") REFERENCES "public"."app_installs"("install_id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
ALTER TABLE "story_activity" ADD CONSTRAINT "story_activity_install_id_app_installs_install_id_fk" FOREIGN KEY ("install_id") REFERENCES "public"."app_installs"("install_id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
CREATE INDEX "quiz_activity_day_idx" ON "quiz_activity" USING btree ("day");--> statement-breakpoint
CREATE INDEX "story_activity_story_idx" ON "story_activity" USING btree ("story_id","day");