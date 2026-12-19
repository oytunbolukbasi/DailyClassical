CREATE TABLE "path_activity" (
	"install_id" uuid NOT NULL,
	"day" date NOT NULL,
	"path_id" text NOT NULL,
	"step" smallint DEFAULT 0 NOT NULL,
	"opens" integer DEFAULT 0 NOT NULL,
	"completes" integer DEFAULT 0 NOT NULL,
	CONSTRAINT "path_activity_install_id_day_path_id_step_pk" PRIMARY KEY("install_id","day","path_id","step")
);
--> statement-breakpoint
CREATE TABLE "path_progress" (
	"user_id" uuid NOT NULL,
	"path_id" text NOT NULL,
	"step" smallint NOT NULL,
	"day" date NOT NULL,
	CONSTRAINT "path_progress_user_id_path_id_step_pk" PRIMARY KEY("user_id","path_id","step")
);
--> statement-breakpoint
ALTER TABLE "path_activity" ADD CONSTRAINT "path_activity_install_id_app_installs_install_id_fk" FOREIGN KEY ("install_id") REFERENCES "public"."app_installs"("install_id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
ALTER TABLE "path_progress" ADD CONSTRAINT "path_progress_user_id_users_id_fk" FOREIGN KEY ("user_id") REFERENCES "public"."users"("id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
CREATE INDEX "path_activity_day_idx" ON "path_activity" USING btree ("day");