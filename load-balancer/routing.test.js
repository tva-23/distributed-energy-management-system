const {test}=require('node:test');const assert=require('node:assert/strict');const {replicaIndex}=require('./routing');
test('same id always chooses same replica',()=>{for(const id of ['device-a','device-b','any-uuid'])assert.equal(replicaIndex(id),replicaIndex(id));});
test('only configured replicas selected',()=>{for(let i=0;i<1000;i++)assert.ok([0,1].includes(replicaIndex('device-'+i)));});
test('blank identifiers rejected',()=>assert.throws(()=>replicaIndex('')));
