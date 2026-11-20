public class Demo {
	public static void main(String[] args){
		AircraftArrivalGenerator generator=new AircraftArrivalGenerator();
	 	generator.add(new Aircraft("AC001","MAIL",0));
 		generator.add(new Aircraft("AC002","MAIL",4));
 		generator.add(new Aircraft("AC003","MAIL",8));
		
		ArrivalProcessingStation station=new ArrivalProcessingStation();
		station.configure(3);
		station.addClosure(3,4);
			
		for(int tick=0;tick<=12;tick++){
			if(station.completeIfDue(tick)){
				System.out.println("Completed at tick "+tick+"; total "+station.processed());
			}
			while(generator.hasAtTick(tick)){
				Aircraft aircraft=generator.take();
				System.out.println("Arrival "+aircraft.getId()+" at "+tick);
				if(station.start(aircraft,tick)){
					System.out.println("Started "+station.getCurrentAircraftId());
				}else{
					System.out.println("Station unavailable; demo does not implement a queue");
				}
			}
		}
	}
}
