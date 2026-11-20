public class Aircraft {
	private String id;
	private String category;
	private int arrivalTick;

	public Aircraft(String id,String category,int arrivalTick){
	 	if(id==null||category==null||id.length()==0||category.length()==0||arrivalTick<0){
	 		throw new IllegalArgumentException("invalid aircraft");
	 	}
	 	this.id=id;
	 	this.category=category;
	 	this.arrivalTick=arrivalTick;
	}
	public String getId(){return id;}
	public String getCategory(){return category;}
	public int getArrivalTick(){return arrivalTick;}
}