CREATE TABLE "in_app_deliveries" (
	"install_id" uuid NOT NULL,
	"message_id" uuid NOT NULL,
	"offered_at" timestamp with time zone DEFAULT now() NOT NULL,
	CONSTRAINT "in_app_deliveries_install_id_message_id_pk" PRIMARY KEY("install_id","message_id")
);
--> statement-breakpoint
CREATE TABLE "paywall_activity" (
	"install_id" uuid NOT NULL,
	"day" date NOT NULL,
	"source" text NOT NULL,
	"opens" integer DEFAULT 0 NOT NULL,
	CONSTRAINT "paywall_activity_install_id_day_source_pk" PRIMARY KEY("install_id","day","source")
);
--> statement-breakpoint
ALTER TABLE "in_app_messages" ADD COLUMN "segment" text;--> statement-breakpoint
ALTER TABLE "in_app_messages" ADD COLUMN "segment_days" integer;--> statement-breakpoint
ALTER TABLE "in_app_messages" ADD COLUMN "segment_min" integer;--> statement-breakpoint
ALTER TABLE "push_campaigns" ADD COLUMN "segment" text;--> statement-breakpoint
ALTER TABLE "push_campaigns" ADD COLUMN "segment_days" integer;--> statement-breakpoint
ALTER TABLE "push_campaigns" ADD COLUMN "segment_min" integer;--> statement-breakpoint
ALTER TABLE "in_app_deliveries" ADD CONSTRAINT "in_app_deliveries_message_id_in_app_messages_id_fk" FOREIGN KEY ("message_id") REFERENCES "public"."in_app_messages"("id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
ALTER TABLE "paywall_activity" ADD CONSTRAINT "paywall_activity_install_id_app_installs_install_id_fk" FOREIGN KEY ("install_id") REFERENCES "public"."app_installs"("install_id") ON DELETE cascade ON UPDATE no action;--> statement-breakpoint
CREATE INDEX "in_app_deliveries_message_idx" ON "in_app_deliveries" USING btree ("message_id");--> statement-breakpoint
CREATE INDEX "paywall_activity_day_idx" ON "paywall_activity" USING btree ("day");