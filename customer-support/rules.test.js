const {test}=require('node:test'),assert=require('node:assert/strict');const {rules,answer}=require('./rules');
test('at least 10 rules',()=>assert.ok(rules.length>=10));
test('diacritics supported',()=>assert.ok(answer('Cum văd notificările?')));
test('unknown answer escalates to human',()=>assert.equal(answer('QXZ 9999'),null));
