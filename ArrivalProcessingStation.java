public class ArrivalProcessingStation {
	private int serviceTicks=1;
	private int completionTick=-1;
	private int completed=0;
	private int closureCount=0;
	private ClosureWindow[] closures=new ClosureWindow[200];
	private Aircraft currentAircraft;

	public void configure(int service){
	 	if(service<=0){
	 		throw new IllegalArgumentException("invalid service");
	 	}
	 	serviceTicks=service;
	}
	public void addClosure(int start,int end){
	 	if(closureCount==closures.length){
	 		throw new IllegalArgumentException("too many closures");
	 	}
	 	closures[closureCount++]=new ClosureWindow(start,end);
	}
	public boolean completeIfDue(int tick){
	 	if(currentAircraft!=null&&completionTick==tick){
	 		completionTick=-1;
	 		currentAircraft=null;
	 		completed++;
	 		return true;
	 	}
	 	return false;
	}
	public boolean canStart(int tick){
	 	if(currentAircraft!=null){
	 		return false;
	 	}
	 	for(int i=0;i<closureCount;i++){
	 		if(closures[i].contains(tick)){
	 			return false;
	 		}
	 	}
	 	return true;
	}
	public boolean start(Aircraft a,int tick){
	 	if(a==null){
	 		throw new IllegalArgumentException("invalid aircraft");
	 	}
	 	if(!canStart(tick)){
	 		return false;
	 	}
	 	currentAircraft=a;
	 	completionTick=tick+serviceTicks;
	 	return true;
	}
	public boolean busy(){return currentAircraft!=null;}
	public int processed(){return completed;}
	public String getCurrentAircraftId(){return currentAircraft==null?"":currentAircraft.getId();}
}