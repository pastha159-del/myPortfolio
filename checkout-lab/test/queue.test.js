const test = require('node:test')
const assert = require('node:assert/strict')
const simulate = require('../simulator')
test('empty store',()=>assert.equal(simulate([],2).mean,0))
test('idle time',()=>assert.equal(simulate([[0,2],[3,1]],1).mean,0))
test('simultaneous arrivals',()=>assert.equal(simulate([[0,2],[0,4],[0,2]],2).max,2))
test('exact departure frees lane',()=>assert.equal(simulate([[0,2],[2,1]],1,'separate').max,0))
test('policies differ when two lines look equally short',()=>{
  const visits = [[0,10],[0,2],[1,1]]
  assert.equal(simulate(visits,2).max,1)
  assert.equal(simulate(visits,2,'separate').max,9)
})
test('nearest rank percentile',()=>assert.equal(simulate(Array(20).fill([0,1]),1).p95,18))
test('invalid inputs',()=>{
  for (const args of [[[],0],[[[1,2],[0,2]],2],[[[0,-1]],1],[[],2,'unknown']])
    assert.throws(()=>simulate(...args),RangeError)
})
