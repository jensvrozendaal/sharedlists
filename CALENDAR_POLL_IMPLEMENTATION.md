# Calendar Poll Feature Implementation Summary

## Overview
I've successfully implemented a comprehensive calendar poll feature for your SharedLists application. This feature allows users to create polls where each option has a date/time, and the winning option (or a manually selected one) can be converted into a calendar item.

## What Was Implemented

### 1. **New Domain Entities**

#### CalendarPoll (extends Poll)
- `calendarDescription`: Description specifically for when the poll is converted to a calendar item
- `convertedToCalendar`: Boolean flag to track if already converted
- `calendarItemId`: UUID reference to the created calendar item (if converted)

#### Enhanced PollOption
- `startDateTime`: Start time for calendar poll options
- `endDateTime`: End time for calendar poll options
- Backward compatible - these fields are nullable for regular polls

### 2. **DTOs Created**

- **CreateCalendarPollRequest**: For creating calendar polls with datetime options
- **CalendarPollOptionRequest**: For specifying poll options with dates
- **CalendarPollResponse**: Response DTO with all calendar poll data including conversion status
- **UpdatePollRequest**: For updating regular polls

### 3. **Repository**

- **CalendarPollRepository**: JPA repository for CalendarPoll entities

### 4. **Service Layer**

#### CalendarPollService
- `createCalendarPoll()`: Create a new calendar poll
- `getCalendarPollById()`: Retrieve a specific calendar poll
- `getCalendarPollsByGroup()`: Get all calendar polls for a group
- `convertToCalendarItem()`: Convert winning option (most votes) to calendar item
- `convertOptionToCalendarItem()`: Convert a specific option to calendar item
- `updateCalendarPoll()`: Update calendar poll (admin/owner only)

#### Enhanced PollService
- `updatePoll()`: Update regular polls (admin/owner only)
- Added `GroupMembershipRepository` dependency for permission checks
- `hasAdminOrOwnerRole()`: Helper method to check user permissions

#### Enhanced CalendarService
- `updateForGroup()`: Update calendar items (admin/owner only)

### 5. **Controllers**

#### CalendarPollController (`/api/v1/groups/{groupId}/calendar-polls`)
- `POST /`: Create a calendar poll
- `GET /{pollId}`: Get a specific calendar poll
- `GET /`: Get all calendar polls for a group
- `PUT /{pollId}`: Update a calendar poll (admin/owner only)
- `POST /{pollId}/convert`: Convert winning option to calendar item
- `POST /{pollId}/convert/{optionId}`: Convert specific option to calendar item

#### Enhanced PollController
- `PUT /{pollId}`: Update a regular poll (admin/owner only)

#### Enhanced CalendarItemController
- `PUT /groups/{groupId}/calendar/items/{itemId}`: Update calendar items (admin/owner only)

## Key Features

### 1. **Two Types of Polls**
- **Regular Polls**: Simple polls with text options (existing functionality preserved)
- **Calendar Polls**: Polls where each option includes a date/time range

### 2. **Permission System**
- **Regular Users**: Can view polls and vote
- **Admins/Owners**: Can create, update, and delete polls and calendar items
- All update operations check for proper permissions

### 3. **Calendar Conversion**
- Calendar polls can be converted to calendar items
- Two conversion options:
  - Automatically select the option with most votes
  - Manually select any specific option
- Once converted, polls are marked to prevent duplicate conversions
- Maintains reference to created calendar item

### 4. **Backward Compatibility**
- Existing poll functionality remains unchanged
- PollOption datetime fields are nullable
- Regular polls continue to work as before

## API Examples

### Create a Calendar Poll
```http
POST /api/v1/groups/{groupId}/calendar-polls
Content-Type: application/json
Authorization: Bearer {token}

{
  "title": "Team Meeting Time",
  "description": "Vote for the best time for our team meeting",
  "calendarDescription": "Weekly Team Sync Meeting",
  "expiresAt": "2026-01-15T23:59:59Z",
  "options": [
    {
      "text": "Monday 10:00-11:00",
      "startDateTime": "2026-01-13T10:00:00Z",
      "endDateTime": "2026-01-13T11:00:00Z"
    },
    {
      "text": "Wednesday 14:00-15:00",
      "startDateTime": "2026-01-15T14:00:00Z",
      "endDateTime": "2026-01-15T15:00:00Z"
    }
  ]
}
```

### Convert Winning Option to Calendar Item
```http
POST /api/v1/groups/{groupId}/calendar-polls/{pollId}/convert
Authorization: Bearer {token}
```

### Convert Specific Option to Calendar Item
```http
POST /api/v1/groups/{groupId}/calendar-polls/{pollId}/convert/{optionId}
Authorization: Bearer {token}
```

### Update a Poll (Admin/Owner Only)
```http
PUT /api/v1/groups/{groupId}/polls/{pollId}
Content-Type: application/json
Authorization: Bearer {token}

{
  "title": "Updated Poll Title",
  "description": "Updated description",
  "expiresAt": "2026-01-20T23:59:59Z"
}
```

### Update a Calendar Item (Admin/Owner Only)
```http
PUT /api/v1/groups/{groupId}/calendar/items/{itemId}
Content-Type: application/json
Authorization: Bearer {token}

{
  "title": "Updated Event",
  "description": "Updated event description",
  "startAt": "2026-01-15T10:00:00Z",
  "endAt": "2026-01-15T11:00:00Z"
}
```

## Database Changes

The following tables will be created/modified by Hibernate:

1. **calendar_polls** (new table, inherits from polls)
   - calendar_description (TEXT)
   - converted_to_calendar (BOOLEAN)
   - calendar_item_id (UUID)

2. **poll_options** (modified)
   - start_datetime (TIMESTAMP, nullable)
   - end_datetime (TIMESTAMP, nullable)

## Testing Recommendations

1. Test creating regular polls (ensure backward compatibility)
2. Test creating calendar polls with datetime options
3. Test voting on both poll types
4. Test permission checks for updates (should fail for regular users)
5. Test converting calendar polls to calendar items
6. Test preventing duplicate conversions
7. Test updating polls and calendar items as admin/owner

## Notes

- All datetime fields use `Instant` for consistency with existing calendar items
- Permission checks use the `GroupMembershipRepository` to verify admin/owner status
- The `convertedToCalendar` flag prevents accidental duplicate conversions
- Calendar poll responses include the `userVoteOptionId` to show which option the current user voted for
- The build completed successfully with no compilation errors

