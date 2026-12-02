ALTER TABLE "in_app_messages" ADD COLUMN "archived_at" timestamp with time zone;--> statement-breakpoint
ALTER TABLE "push_campaigns" ADD COLUMN "archived_at" timestamp with time zone;