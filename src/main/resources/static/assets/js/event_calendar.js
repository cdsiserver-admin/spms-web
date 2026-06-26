
$(document).ready(function(){
	initEventCalendar();
	
});

function initEventCalendar(){
	
	var pathName = window.location.pathname;
	var eventArray = [];
	
	$.ajax({
		url: pathName + "/data",
		success: function(result){
			
			$.each( result , function(index, item){
				var event = new Object;
				event.id = item.type + "-" + item.id;
				event.title = item.title;
				event.start = item.startDateRange;
				event.end = item.endDateRange;
				
				if(item.type == "E"){
					event.color = "#EC407A";
				}
				
				else if(item.type == "H"){
					event.color = "#29B6F6";
				}
				
				else if(item.type == "P"){
					event.color = "#AB47BC";
				}
				
				else if(item.type == "SE"){
					event.color = "#AA3939";
				}
				
				else if(item.type == "SC"){
					event.color = "#FF9800";
				}
				
				eventArray.push(event);
			});
			
			renderEventCalendar(eventArray);
		}
		
	});
	
}


function renderEventCalendar(eventArray){
	
	if (typeof FullCalendar == 'undefined') {
        console.warn('Warning - Fullcalendar files are not loaded.');
        return;
    }

    var calendarEventColorsElement = document.querySelector('.fullcalendar-event-colors');

    // Initialize
    if(calendarEventColorsElement) {
    	
        var calendarEventColorsInit = new FullCalendar.Calendar(calendarEventColorsElement, {
            plugins: [ 'dayGrid', 'interaction' ],
            header: {
                left: 'prev,next today',
                center: 'title',
                right: 'dayGridMonth,dayGridWeek,dayGridDay'
            },
            //defaultDate: '2020-05-15',
            //editable: true,
            events: eventArray
        }).render();
    }

}





















