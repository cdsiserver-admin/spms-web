function withFeeFunc() {
    $("#withFee").on("change rightnow",function(){
        if ($(this).val() == "N") {
            $("#feeAmount").attr("readonly", true);
        } else {
            $('#feeAmount').attr("readonly", false);
        }
    }).triggerHandler("rightnow");
}

function eventDateEnabler(teacher) {
    var eventId = $("#eventId").val();
    var $eventDateFrom = $("#eventDateFrom");
    var $eventDateTo = $("#eventDateTo");

    if(eventId == ""){
        console.log("Create Event");
    } else {
        console.log("Update Event");
        var now = new Date();
        var eventStartDate = new Date($eventDateFrom.val());
        var eventEndDate = new Date($eventDateTo.val());
        if (eventEndDate < now) {
            $(".form-group > :input").attr("readonly", true);
            $("select[readonly]").find("option").not(":selected").attr("disabled", true);
            $("#submitEvent").attr("disabled", true);
            $("#submitEvent").attr("title", "Event has already ended. You cannot update the event anymore.");

        } else if (eventStartDate < now) {
            var toolTipMessage = "Event has already started. You cannot update this field anymore.";
            $eventDateFrom.attr("readonly", true);
            $eventDateFrom.attr("title", toolTipMessage);

            if(teacher == "Teacher") {
                $("#classId").attr("readonly", true);
                $("#classId").attr("title", toolTipMessage);
                $("select[readonly]").find("option").not(":selected").attr("disabled", true);
            }
        }

    }
}