// Times are minutes from opening. Input order breaks simultaneous-arrival ties.
function simulate(customers, lanes, policy = 'pooled') {
  if (!Number.isInteger(lanes) || lanes < 1 || !['pooled','separate'].includes(policy))
    throw new RangeError('Choose a positive lane count and pooled or separate')
  const free = Array(lanes).fill(0)
  const lines = Array.from({length: lanes}, () => [])
  const waits = []
  let previous = 0
  for (const [arrival, service] of customers) {
    if (!Number.isFinite(arrival) || arrival < previous || !Number.isFinite(service) || service <= 0)
      throw new RangeError('Use ordered, nonnegative arrival times and positive service times')
    previous = arrival
    // For separate lines, count everyone still present, including the customer being served.
    const costs = policy === 'pooled' ? free : lines.map(line => {
      while (line.length && line[0] <= arrival) line.shift()
      return line.length
    })
    const lane = costs.indexOf(Math.min(...costs))
    const start = Math.max(arrival, free[lane])
    free[lane] = start + service
    if (policy === 'separate') lines[lane].push(free[lane])
    waits.push(start - arrival)
  }
  const sorted = [...waits].sort((a,b) => a-b)
  return {customers: waits.length, mean: waits.length ? waits.reduce((s,w)=>s+w,0)/waits.length : 0,
    p95: sorted[Math.ceil(.95*sorted.length)-1] ?? 0, max: sorted.at(-1) ?? 0}
}
module.exports = simulate
if (require.main === module) {
  let seed = 42
  function random() {
    seed = (1664525 * seed + 1013904223) >>> 0
    return seed / 2**32
  }
  let time = 0
  const traffic = Array.from({length: 500}, () => [time += -Math.log(1-random()), 1+random()*4])
  const results = []
  for (const lanes of [3,4,5]) for (const policy of ['pooled','separate']) {
    const stats = simulate(traffic,lanes,policy)
    results.push({lanes,policy,...stats,mean:+stats.mean.toFixed(2),p95:+stats.p95.toFixed(2),max:+stats.max.toFixed(2)})
  }
  console.table(results)
}
