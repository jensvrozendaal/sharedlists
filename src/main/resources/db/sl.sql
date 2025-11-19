CREATE TABLE users (
  ID            uuid NOT NULL, 
  email         varchar(100), 
  password_hash varchar(255), 
  display_name  varchar(100), 
  token_version int4, 
  created_at    timestamp(6), 
  is_active     bool, 
  PRIMARY KEY (ID));
CREATE TABLE groups (
  ID         uuid NOT NULL, 
  name       varchar(100), 
  user_ID    uuid NOT NULL, 
  created_at timestamp(6), 
  PRIMARY KEY (ID));
CREATE TABLE memberships (
  groupsID  uuid NOT NULL, 
  usersID   uuid NOT NULL, 
  role      varchar(20) CHECK((role IN ('OWNER','ADMIN','MEMBER'))), 
  joined_at int4, 
  PRIMARY KEY (groupsID, 
  usersID));
CREATE TABLE calendars (
  ID         uuid NOT NULL, 
  groupsID   uuid NOT NULL, 
  name       varchar(100), 
  usersID    uuid NOT NULL, 
  created_at timestamp(6), 
  PRIMARY KEY (ID));
CREATE TABLE calendar_items (
  ID          uuid NOT NULL, 
  "Column"    int4, 
  calendarsID uuid NOT NULL, 
  title       varchar(100), 
  description text, 
  start_at    timestamp(6), 
  end_at      timestamp(6), 
  usersID     uuid NOT NULL, 
  created_at  timestamp(6), 
  PRIMARY KEY (ID));
ALTER TABLE groups ADD CONSTRAINT FKgroups14771 FOREIGN KEY (user_ID) REFERENCES users (ID);
ALTER TABLE memberships ADD CONSTRAINT FKmembership94490 FOREIGN KEY (groupsID) REFERENCES groups (ID);
ALTER TABLE memberships ADD CONSTRAINT FKmembership639865 FOREIGN KEY (usersID) REFERENCES users (ID);
ALTER TABLE calendars ADD CONSTRAINT FKcalendars177881 FOREIGN KEY (groupsID) REFERENCES groups (ID);
ALTER TABLE calendars ADD CONSTRAINT FKcalendars632505 FOREIGN KEY (usersID) REFERENCES users (ID);
ALTER TABLE calendar_items ADD CONSTRAINT FKcalendar_i304783 FOREIGN KEY (calendarsID) REFERENCES calendars (ID);
ALTER TABLE calendar_items ADD CONSTRAINT FKcalendar_i962543 FOREIGN KEY (usersID) REFERENCES users (ID);
