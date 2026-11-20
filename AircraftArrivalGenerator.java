public class AircraftArrivalGenerator {
	private Aircraft[] events=new Aircraft[2000];
	private int count=0;
	private int next=0;

	public void add(Aircraft a){
	 	if(a==null||count==events.length||(count>0&&a.getArrivalTick()<events[count-1].getArrivalTick())){
	 		throw new IllegalArgumentException("invalid arrival event");
	 	}
	 	events[count++]=a;
	}
	public boolean hasAtTick(int tick){return next<count&&events[next].getArrivalTick()==tick;}
	public Aircraft take(){
	 	if(next>=count){
	 		throw new IllegalStateException("generator exhausted");
	 	}
	 	return events[next++];
	}
	public boolean exhausted(){return next==count;}
}