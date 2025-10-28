document.addEventListener("DOMContentLoaded", function () {
    var calendarEl = document.getElementById("calendar");
    var calendar = new FullCalendar.Calendar(calendarEl, {
        initialView: "dayGridMonth",
        height: "630px",
        locale: "ja",
        fixedWeekCount: false,

        eventTimeFormat: {
            hour: "2-digit",
            minute: "2-digit",
        },
        customButtons: {
            myText: {
                text: groupName,
                click: null, // クリック動作なし（テキストとして表示）
            },
        },
        headerToolbar: {
            start: "myText",
            center: "title",
            end: "prev today next",
        },
        events: `http://localhost:8080/calendar-app/api/group/?groupId=${groupId}`,
        eventMouseEnter: function (info) {
            const event = info.event;
            const start = event.start;
            const end = event.end;
            const description = event.extendedProps.description || "";
            const color = event.backgroundColor;
            const groupName = event.extendedProps.groupName;
            const priority = event.extendedProps.priority;
            const location = event.extendedProps.location;

            let content = `
                <div class="event-tooltip">
                <div class="event-tooltip-title" style="border-bottom: 1px solid ${color} ;  padding: 5px 0;">
                <strong>${event.title}</strong>
                </div>
                <div class="event-tooltip-time" style="padding: 3px 0;">
                ${
                    start
                        ? new Intl.DateTimeFormat("ja-JP", {
                              year: "numeric",
                              month: "numeric",
                              day: "numeric",
                              hour: "2-digit",
                              minute: "2-digit",
                          }).format(start)
                        : ""
                } - ${
                end
                    ? new Intl.DateTimeFormat("ja-JP", {
                          year: "numeric",
                          month: "numeric",
                          day: "numeric",
                          hour: "2-digit",
                          minute: "2-digit",
                      }).format(end)
                    : ""
            }
                </div>
                ${
                    description
                        ? `<div class="event-tooltip-description">${description}</div>`
                        : ""
                }
                ${
                    groupName
                        ? `<div class="event-tooltip-groupName" style="padding-top: 3px;">グループ: ${groupName}</div>`
                        : ""
                }
                ${
                    location
                        ? `<div class="event-tooltip-location" style="padding-top: 3px;">場所: ${location}</div>`
                        : ""
                }
                ${
                    priority
                        ? `<div class="event-tooltip-priority" style="padding-top: 3px;">優先度: ${priority}</div>`
                        : ""
                }
                </div>
                `;

            tippy(info.el, {
                content: content,
                placement: "right",
                theme: "light-border",
                animation: "fade",
                duration: [100, 100],
                delay: [0, 0],
                allowHTML: true,
            });
        },
        eventMouseLeave: function (info) {
            if (info.el._tippy) {
                info.el._tippy.destroy();
            }
        },
    });
    calendar.render();
});
