const amqp=require('amqplib');
const {replicaIndex}=require('./routing');
const url=process.env.AMQP_URL||'amqp://ems:ems_dev_password@rabbitmq:5672';
const source='device.measurements',dest=['monitoring.ingest.1','monitoring.ingest.2'];
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
async function main(){
 for(;;){try{
  const conn=await amqp.connect(url);const ch=await conn.createConfirmChannel();
  await ch.assertQueue(source,{durable:true});for(const q of dest)await ch.assertQueue(q,{durable:true});
  await ch.prefetch(10);
  console.log('Load Balancer: consuming',source,'->',dest);
  await ch.consume(source, async msg=>{
   if(!msg)return;
   try{
    const data=JSON.parse(msg.content.toString());
    const queue=dest[replicaIndex(data.device_id,dest.length)];
    ch.sendToQueue(queue,msg.content,{persistent:true,contentType:'application/json',messageId:msg.properties.messageId});
    await ch.waitForConfirms();ch.ack(msg);
    console.log('routed device='+data.device_id+' to '+queue);
   }catch(e){console.error('Routing failed:',e.message);ch.nack(msg,false,false);}
  },{noAck:false});
  await new Promise(resolve=>conn.on('close',resolve));
 }catch(e){console.error(e.message);}await sleep(3000);}
}
main().catch(e=>{console.error(e);process.exit(1)});
