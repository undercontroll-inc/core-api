CREATE TABLE support_ticket (
    id uuid PRIMARY KEY, user_id integer NOT NULL, client_report_id uuid,
    origin varchar(16) NOT NULL, status varchar(16) NOT NULL, opened_at timestamptz NOT NULL,
    content varchar(4000), screen_opened varchar(255), os varchar(255), device_model varchar(255),
    app_version varchar(255), stack_trace varchar(16000), user_phone varchar(255), user_email varchar(255),
    closed_at timestamptz, closed_by integer, resolution varchar(2000),
    UNIQUE (user_id, client_report_id)
);
CREATE INDEX support_ticket_by_status ON support_ticket (status, opened_at DESC, id DESC);
CREATE INDEX support_ticket_recent ON support_ticket (opened_at DESC, id DESC);
CREATE TABLE ticket_delivery (
    id uuid PRIMARY KEY REFERENCES support_ticket(id), state varchar(16) NOT NULL,
    created_at timestamptz NOT NULL, due_at timestamptz, attempts integer NOT NULL, lease uuid
);
CREATE INDEX ticket_delivery_due ON ticket_delivery (state, due_at);
