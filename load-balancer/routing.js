const crypto=require('node:crypto');
// Stable per-device routing: all readings from the same device reach one replica.
function replicaIndex(deviceId,count=2){
 if(typeof deviceId!=='string'||!deviceId.trim()) throw Error('Missing device_id');
 const hash=crypto.createHash('sha256').update(deviceId).digest();
 return hash.readUInt32BE(0)%count;
}
module.exports={replicaIndex};
